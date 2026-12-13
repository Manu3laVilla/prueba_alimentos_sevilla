import { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { StdioServerTransport } from '@modelcontextprotocol/sdk/server/stdio.js';
import { DatabaseSync } from 'node:sqlite';
import bcrypt from 'bcryptjs';
import { z } from 'zod';

const { MCP_DB_PATH, MCP_USER_EMAIL, MCP_USER_PASSWORD } = process.env;

if (!MCP_DB_PATH || !MCP_USER_EMAIL || !MCP_USER_PASSWORD) {
	console.error(
		'Configura MCP_DB_PATH, MCP_USER_EMAIL y MCP_USER_PASSWORD (ver .env.example).',
	);
	process.exit(1);
}

const db = new DatabaseSync(MCP_DB_PATH, { readOnly: true });

const ETIQUETAS_AREA = {
	TECNOLOGIA: 'Tecnología',
	FINANZAS: 'Finanzas',
	RECURSOS_HUMANOS: 'Recursos Humanos',
	OPERACIONES: 'Operaciones',
};

const ETIQUETAS_PRIORIDAD = {
	BAJA: 'Baja',
	MEDIA: 'Media',
	ALTA: 'Alta',
};

const consultaUsuario = db.prepare(
	'SELECT id, password_hash FROM usuarios WHERE email = ?',
);

const consultaPendientes = db.prepare(`
	SELECT id, titulo, area, prioridad, creado_en
	FROM solicitudes
	WHERE estado = 'PENDIENTE'
	ORDER BY creado_en DESC
	LIMIT ?
`);

function autenticar() {
	const fila = consultaUsuario.get(MCP_USER_EMAIL);
	if (!fila || !bcrypt.compareSync(MCP_USER_PASSWORD, fila.password_hash)) {
		throw new Error('Acceso denegado: credenciales MCP inválidas');
	}
}

function mapearFila(fila) {
	return {
		codigo: `SOL-${String(fila.id).padStart(3, '0')}`,
		titulo: fila.titulo,
		area: ETIQUETAS_AREA[fila.area] ?? fila.area,
		prioridad: ETIQUETAS_PRIORIDAD[fila.prioridad] ?? fila.prioridad,
		creadoEn: fila.creado_en,
	};
}

const server = new McpServer({
	name: 'solicitudes-mcp',
	version: '1.0.0',
});

server.registerTool(
	'consultar_solicitudes_pendientes',
	{
		title: 'Consultar solicitudes pendientes',
		description:
			'Devuelve las solicitudes internas en estado Pendiente (solo lectura).',
		inputSchema: {
			limite: z.number().int().min(1).max(50).optional(),
		},
		annotations: {
			readOnlyHint: true,
			destructiveHint: false,
			idempotentHint: true,
			openWorldHint: false,
		},
	},
	async ({ limite }) => {
		try {
			autenticar();
			const tope = limite ?? 50;
			const filas = consultaPendientes.all(tope);
			const datos = filas.map(mapearFila);
			return {
				content: [
					{
						type: 'text',
						text: JSON.stringify(datos, null, 2),
					},
				],
			};
		}
		catch (error) {
			const mensaje =
				error instanceof Error
					? error.message
					: 'No se pudieron consultar las solicitudes pendientes';
			return {
				isError: true,
				content: [{ type: 'text', text: mensaje }],
			};
		}
	},
);

const transport = new StdioServerTransport();
await server.connect(transport);