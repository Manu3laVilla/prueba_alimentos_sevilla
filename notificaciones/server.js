import { createServer } from 'node:http';
import { pathToFileURL } from 'node:url';

const MAX_CUERPO_BYTES = 10 * 1024;
const PRIORIDADES_VALIDAS = new Set(['Baja', 'Media', 'Alta']);

export function crearServidor(opciones = {}) {
	const delayMs = Number(opciones.delayMs ?? process.env.NOTIF_DELAY_MS ?? 0);
	let contador = 0;

	const server = createServer((req, res) => {
		void atenderSolicitud(req, res);
	});

	async function atenderSolicitud(req, res) {
		const ruta = extraerRuta(req.url);

		if (ruta !== '/notificaciones') {
			responderJson(res, 404, { error: 'no_encontrado' });
			return;
		}

		if (req.method !== 'POST') {
			res.writeHead(405, { 'Content-Type': 'application/json; charset=utf-8' });
			res.end();
			return;
		}

		const contentType = req.headers['content-type'] ?? '';
		if (!contentType.includes('application/json')) {
			responderJson(res, 400, { error: 'datos_invalidos' });
			return;
		}

		let cuerpoTexto;
		try {
			cuerpoTexto = await leerCuerpo(req, MAX_CUERPO_BYTES);
		}
		catch {
			responderJson(res, 400, { error: 'datos_invalidos' });
			return;
		}

		const datos = validarCuerpo(cuerpoTexto);
		if (!datos) {
			registrarEvento({
				resultado: 'rechazada',
				solicitud_id: null,
				prioridad: null,
				id: null,
			});
			responderJson(res, 400, { error: 'datos_invalidos' });
			return;
		}

		if (delayMs > 0) {
			await esperar(delayMs);
		}

		contador += 1;
		const id = `NOT-${String(contador).padStart(3, '0')}`;
		registrarEvento({
			resultado: 'recibida',
			id,
			solicitud_id: datos.solicitud_id,
			prioridad: datos.prioridad,
		});
		responderJson(res, 201, { id, estado: 'recibida' });
	}

	return { server };
}

function extraerRuta(urlSolicitud) {
	if (!urlSolicitud) {
		return '';
	}
	const indiceQuery = urlSolicitud.indexOf('?');
	return indiceQuery === -1 ? urlSolicitud : urlSolicitud.slice(0, indiceQuery);
}

function leerCuerpo(req, maxBytes) {
	return new Promise((resolve, reject) => {
		const partes = [];
		let total = 0;

		req.on('data', (chunk) => {
			total += chunk.length;
			if (total > maxBytes) {
				reject(new Error('cuerpo_demasiado_grande'));
				req.destroy();
				return;
			}
			partes.push(chunk);
		});

		req.on('end', () => {
			resolve(Buffer.concat(partes).toString('utf8'));
		});

		req.on('error', reject);
	});
}

function validarCuerpo(cuerpoTexto) {
	let valor;
	try {
		valor = JSON.parse(cuerpoTexto);
	}
	catch {
		return null;
	}

	if (typeof valor !== 'object' || valor === null || Array.isArray(valor)) {
		return null;
	}

	const solicitudId = valor.solicitud_id;
	const titulo = valor.titulo;
	const prioridad = valor.prioridad;

	if (typeof solicitudId !== 'string' || typeof titulo !== 'string') {
		return null;
	}

	const solicitudIdRecortado = solicitudId.trim();
	const tituloRecortado = titulo.trim();

	if (!solicitudIdRecortado || !tituloRecortado) {
		return null;
	}

	if (typeof prioridad !== 'string' || !PRIORIDADES_VALIDAS.has(prioridad)) {
		return null;
	}

	return {
		solicitud_id: solicitudIdRecortado,
		titulo: tituloRecortado,
		prioridad,
	};
}

function responderJson(res, status, cuerpo) {
	const texto = JSON.stringify(cuerpo);
	res.writeHead(status, {
		'Content-Type': 'application/json; charset=utf-8',
		'Content-Length': Buffer.byteLength(texto),
	});
	res.end(texto);
}

function registrarEvento({ resultado, id, solicitud_id, prioridad }) {
	console.log(
		JSON.stringify({
			fecha: new Date().toISOString(),
			resultado,
			id,
			solicitud_id,
			prioridad,
		}),
	);
}

function esperar(milisegundos) {
	return new Promise((resolve) => {
		setTimeout(resolve, milisegundos);
	});
}

if (pathToFileURL(process.argv[1]).href === import.meta.url) {
	const host = process.env.NOTIF_HOST ?? '127.0.0.1';
	const port = Number(process.env.NOTIF_PORT ?? 4000);
	const delayMs = Number(process.env.NOTIF_DELAY_MS ?? 0);
	const { server } = crearServidor({ delayMs });

	server.listen(port, host, () => {
		console.log(`Servicio de notificaciones (simulado) en http://${host}:${port}`);
	});

	const cerrar = () => {
		server.close(() => {
			process.exit(0);
		});
	};

	process.on('SIGINT', cerrar);
	process.on('SIGTERM', cerrar);
}