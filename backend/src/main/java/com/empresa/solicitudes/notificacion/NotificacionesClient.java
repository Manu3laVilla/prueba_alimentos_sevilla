package com.empresa.solicitudes.notificacion;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.Map;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.empresa.solicitudes.solicitud.Prioridad;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class NotificacionesClient {

	private static final Logger log = LoggerFactory.getLogger(NotificacionesClient.class);

	private static final Pattern ID_VALIDO = Pattern.compile("^NOT-[0-9]+$");

	private final RestClient notificacionesRestClient;

	private final ObjectMapper objectMapper;

	public NotificacionesClient(
			@Qualifier("notificacionesRestClient") RestClient notificacionesRestClient,
			ObjectMapper objectMapper) {
		this.notificacionesRestClient = notificacionesRestClient;
		this.objectMapper = objectMapper;
	}

	public String enviar(String solicitudId, String titulo, Prioridad prioridad) {
		long inicioNanos = System.nanoTime();
		Map<String, String> cuerpo = Map.of(
				"solicitud_id", solicitudId,
				"titulo", titulo,
				"prioridad", prioridad.getEtiqueta());

		try {
			ResponseEntity<String> respuesta = notificacionesRestClient.post()
					.uri("/notificaciones")
					.contentType(MediaType.APPLICATION_JSON)
					.body(cuerpo)
					.retrieve()
					.toEntity(String.class);

			if (respuesta.getStatusCode().value() != 201) {
				registrarLog(solicitudId, "respuesta_invalida", duracionMs(inicioNanos));
				throw new RespuestaInvalidaException("Estado HTTP inesperado: " + respuesta.getStatusCode().value());
			}

			String notificacionId = validarCuerpoExito(respuesta.getBody());
			registrarLog(solicitudId, "recibida", duracionMs(inicioNanos));
			return notificacionId;
		}
		catch (RespuestaInvalidaException ex) {
			registrarLog(solicitudId, "respuesta_invalida", duracionMs(inicioNanos));
			throw ex;
		}
		catch (ResourceAccessException ex) {
			RuntimeException traducida = traducirErrorRed(ex);
			registrarLog(solicitudId, codigoResultado(traducida), duracionMs(inicioNanos));
			throw traducida;
		}
		catch (RestClientResponseException ex) {
			registrarLog(solicitudId, "respuesta_invalida", duracionMs(inicioNanos));
			throw new RespuestaInvalidaException(ex);
		}
	}

	private String validarCuerpoExito(String cuerpoJson) {
		if (cuerpoJson == null || cuerpoJson.isBlank()) {
			throw new RespuestaInvalidaException("Cuerpo de respuesta vacío");
		}
		try {
			JsonNode nodo = objectMapper.readTree(cuerpoJson);
			String id = texto(nodo.get("id"));
			String estado = texto(nodo.get("estado"));
			if (id == null || !ID_VALIDO.matcher(id).matches()) {
				throw new RespuestaInvalidaException("Identificador de notificación inválido");
			}
			if (!"recibida".equals(estado)) {
				throw new RespuestaInvalidaException("Estado de notificación inválido");
			}
			return id;
		}
		catch (RespuestaInvalidaException ex) {
			throw ex;
		}
		catch (Exception ex) {
			throw new RespuestaInvalidaException(ex);
		}
	}

	private static String texto(JsonNode nodo) {
		if (nodo == null || nodo.isNull()) {
			return null;
		}
		return nodo.asText();
	}

	private static RuntimeException traducirErrorRed(ResourceAccessException ex) {
		Throwable causa = ex.getCause();
		while (causa != null) {
			if (causa instanceof HttpTimeoutException || causa instanceof SocketTimeoutException) {
				return new TimeoutNotificacionException(causa);
			}
			if (causa instanceof ConnectException) {
				return new ServicioNoDisponibleException(causa);
			}
			causa = causa.getCause();
		}
		return new ServicioNoDisponibleException(ex);
	}

	private static long duracionMs(long inicioNanos) {
		return (System.nanoTime() - inicioNanos) / 1_000_000L;
	}

	private void registrarLog(String solicitudId, String resultado, long duracionMs) {
		if ("recibida".equals(resultado)) {
			log.info("notificacion solicitudId={} resultado={} duracionMs={}", solicitudId, resultado, duracionMs);
		}
		else {
			log.warn("notificacion solicitudId={} resultado={} duracionMs={}", solicitudId, resultado, duracionMs);
		}
	}

	private static String codigoResultado(RuntimeException ex) {
		if (ex instanceof TimeoutNotificacionException) {
			return TimeoutNotificacionException.CODIGO;
		}
		if (ex instanceof ServicioNoDisponibleException) {
			return ServicioNoDisponibleException.CODIGO;
		}
		return RespuestaInvalidaException.CODIGO;
	}

}