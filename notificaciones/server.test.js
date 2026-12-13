import { test } from 'node:test';
import assert from 'node:assert/strict';
import { crearServidor } from './server.js';

function iniciarServidorPrueba() {
	const { server } = crearServidor({ delayMs: 0 });
	return new Promise((resolve, reject) => {
		server.once('error', reject);
		server.listen(0, '127.0.0.1', () => {
			const direccion = server.address();
			const puerto = typeof direccion === 'object' && direccion ? direccion.port : 0;
			resolve({
				server,
				baseUrl: `http://127.0.0.1:${puerto}`,
			});
		});
	});
}

function cerrarServidor(server) {
	return new Promise((resolve, reject) => {
		server.close((error) => {
			if (error) {
				reject(error);
				return;
			}
			resolve();
		});
	});
}

test('POST válido responde 201 con id incremental', async () => {
	const { server, baseUrl } = await iniciarServidorPrueba();
	try {
		const primera = await fetch(`${baseUrl}/notificaciones`, {
			method: 'POST',
			headers: { 'Content-Type': 'application/json' },
			body: JSON.stringify({
				solicitud_id: 'SOL-001',
				titulo: 'Error de facturación',
				prioridad: 'Alta',
			}),
		});
		assert.equal(primera.status, 201);
		assert.deepEqual(await primera.json(), { id: 'NOT-001', estado: 'recibida' });

		const segunda = await fetch(`${baseUrl}/notificaciones`, {
			method: 'POST',
			headers: { 'Content-Type': 'application/json' },
			body: JSON.stringify({
				solicitud_id: 'SOL-002',
				titulo: 'Otra solicitud',
				prioridad: 'Media',
			}),
		});
		assert.equal(segunda.status, 201);
		assert.deepEqual(await segunda.json(), { id: 'NOT-002', estado: 'recibida' });
	}
	finally {
		await cerrarServidor(server);
	}
});

test('rechaza cuerpos inválidos con 400 datos_invalidos', async () => {
	const { server, baseUrl } = await iniciarServidorPrueba();
	try {
		const solicitudIdVacio = await fetch(`${baseUrl}/notificaciones`, {
			method: 'POST',
			headers: { 'Content-Type': 'application/json' },
			body: JSON.stringify({ solicitud_id: '', titulo: 'x', prioridad: 'Urgente' }),
		});
		assert.equal(solicitudIdVacio.status, 400);
		assert.deepEqual(await solicitudIdVacio.json(), { error: 'datos_invalidos' });

		const sinTitulo = await fetch(`${baseUrl}/notificaciones`, {
			method: 'POST',
			headers: { 'Content-Type': 'application/json' },
			body: JSON.stringify({ solicitud_id: 'SOL-001', prioridad: 'Alta' }),
		});
		assert.equal(sinTitulo.status, 400);
		assert.deepEqual(await sinTitulo.json(), { error: 'datos_invalidos' });

		const prioridadInvalida = await fetch(`${baseUrl}/notificaciones`, {
			method: 'POST',
			headers: { 'Content-Type': 'application/json' },
			body: JSON.stringify({
				solicitud_id: 'SOL-001',
				titulo: 'Título válido largo',
				prioridad: 'Urgente',
			}),
		});
		assert.equal(prioridadInvalida.status, 400);
		assert.deepEqual(await prioridadInvalida.json(), { error: 'datos_invalidos' });

		const jsonRoto = await fetch(`${baseUrl}/notificaciones`, {
			method: 'POST',
			headers: { 'Content-Type': 'application/json' },
			body: '{',
		});
		assert.equal(jsonRoto.status, 400);
		assert.deepEqual(await jsonRoto.json(), { error: 'datos_invalidos' });

		const contentTypeIncorrecto = await fetch(`${baseUrl}/notificaciones`, {
			method: 'POST',
			headers: { 'Content-Type': 'text/plain' },
			body: 'texto',
		});
		assert.equal(contentTypeIncorrecto.status, 400);
		assert.deepEqual(await contentTypeIncorrecto.json(), { error: 'datos_invalidos' });
	}
	finally {
		await cerrarServidor(server);
	}
});

test('ruta desconocida responde 404 no_encontrado', async () => {
	const { server, baseUrl } = await iniciarServidorPrueba();
	try {
		const respuesta = await fetch(`${baseUrl}/otra-ruta`, { method: 'GET' });
		assert.equal(respuesta.status, 404);
		assert.deepEqual(await respuesta.json(), { error: 'no_encontrado' });
	}
	finally {
		await cerrarServidor(server);
	}
});