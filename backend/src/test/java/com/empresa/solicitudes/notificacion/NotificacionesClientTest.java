package com.empresa.solicitudes.notificacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import com.empresa.solicitudes.solicitud.Prioridad;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

class NotificacionesClientTest {

	private static final long CONNECT_MS = 500;

	private static final long READ_MS = 3_000;

	@Test
	void respuesta201ValidaEsExitosa() throws Exception {
		try (ServidorMock servidor = ServidorMock.responder(201, """
				{"id":"NOT-001","estado":"recibida"}
				""", 0)) {
			NotificacionesClient cliente = clienteParaBaseUrl(servidor.baseUrl());
			String id = cliente.enviar("SOL-001", "Error de facturación", Prioridad.ALTA);
			assertEquals("NOT-001", id);
		}
	}

	@Test
	void respuesta400LanzaRespuestaInvalida() throws Exception {
		try (ServidorMock servidor = ServidorMock.responder(400, """
				{"error":"datos_invalidos"}
				""", 0)) {
			NotificacionesClient cliente = clienteParaBaseUrl(servidor.baseUrl());
			assertThrows(RespuestaInvalidaException.class,
					() -> cliente.enviar("SOL-001", "Título válido de prueba", Prioridad.MEDIA));
		}
	}

	@Test
	void respuesta201ConEstadoIncorrectoLanzaRespuestaInvalida() throws Exception {
		try (ServidorMock servidor = ServidorMock.responder(201, """
				{"id":"NOT-002","estado":"otra"}
				""", 0)) {
			NotificacionesClient cliente = clienteParaBaseUrl(servidor.baseUrl());
			assertThrows(RespuestaInvalidaException.class,
					() -> cliente.enviar("SOL-001", "Título válido de prueba", Prioridad.MEDIA));
		}
	}

	@Test
	void puertoSinServidorLanzaServicioNoDisponible() throws Exception {
		int puertoLibre = puertoLibre();
		NotificacionesClient cliente = clienteParaBaseUrl("http://127.0.0.1:" + puertoLibre);
		assertThrows(ServicioNoDisponibleException.class,
				() -> cliente.enviar("SOL-001", "Título válido de prueba", Prioridad.BAJA));
	}

	@Test
	void servidorLentoLanzaTimeoutAntesDeCincoSegundos() throws Exception {
		try (ServidorMock servidor = ServidorMock.responder(201, """
				{"id":"NOT-003","estado":"recibida"}
				""", 6_000)) {
			NotificacionesClient cliente = clienteParaBaseUrl(servidor.baseUrl());
			long inicio = System.nanoTime();
			assertThrows(TimeoutNotificacionException.class,
					() -> cliente.enviar("SOL-001", "Título válido de prueba", Prioridad.ALTA));
			long duracionMs = (System.nanoTime() - inicio) / 1_000_000L;
			assertTrue(duracionMs < 5_500, "duracionMs=" + duracionMs);
		}
	}

	private static NotificacionesClient clienteParaBaseUrl(String baseUrl) {
		var httpClient = java.net.http.HttpClient.newBuilder()
				.connectTimeout(Duration.ofMillis(CONNECT_MS))
				.build();
		JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
		factory.setReadTimeout(Duration.ofMillis(READ_MS));
		RestClient restClient = RestClient.builder()
				.baseUrl(baseUrl)
				.requestFactory(factory)
				.build();
		return new NotificacionesClient(restClient, new ObjectMapper());
	}

	private static int puertoLibre() throws IOException {
		try (ServerSocket socket = new ServerSocket(0)) {
			return socket.getLocalPort();
		}
	}

	private static final class ServidorMock implements AutoCloseable {

		private final HttpServer servidor;

		private final String baseUrl;

		private ServidorMock(HttpServer servidor) {
			this.servidor = servidor;
			int puerto = servidor.getAddress().getPort();
			this.baseUrl = "http://127.0.0.1:" + puerto;
		}

		static ServidorMock responder(int status, String cuerpoJson, long retrasoMs) throws IOException {
			HttpServer servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
			servidor.createContext("/notificaciones", exchange -> {
				try {
					manejar(exchange, status, cuerpoJson, retrasoMs);
				}
				catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
				}
			});
			servidor.setExecutor(Executors.newCachedThreadPool());
			servidor.start();
			return new ServidorMock(servidor);
		}

		String baseUrl() {
			return baseUrl;
		}

		private static void manejar(HttpExchange exchange, int status, String cuerpoJson, long retrasoMs)
				throws IOException, InterruptedException {
			if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
				exchange.sendResponseHeaders(405, -1);
				exchange.close();
				return;
			}
			if (retrasoMs > 0) {
				Thread.sleep(retrasoMs);
			}
			byte[] bytes = cuerpoJson.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(status, bytes.length);
			try (OutputStream salida = exchange.getResponseBody()) {
				salida.write(bytes);
			}
			exchange.close();
		}

		@Override
		public void close() {
			servidor.stop(0);
		}

	}

}