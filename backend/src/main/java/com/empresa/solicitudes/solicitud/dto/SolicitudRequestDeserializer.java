package com.empresa.solicitudes.solicitud.dto;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.empresa.solicitudes.common.CampoError;
import com.empresa.solicitudes.common.ValidacionSolicitudException;
import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Estado;
import com.empresa.solicitudes.solicitud.Prioridad;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

public class SolicitudRequestDeserializer extends JsonDeserializer<SolicitudRequest> {

	@Override
	public SolicitudRequest deserialize(JsonParser parser, DeserializationContext context) throws IOException {
		JsonNode nodo = context.readTree(parser);
		List<CampoError> errores = new ArrayList<>();

		String titulo = textoRecortado(nodo.get("titulo"));
		validarTitulo(titulo, errores);

		String descripcion = textoRecortado(nodo.get("descripcion"));
		validarDescripcion(descripcion, errores);

		Area area = parsearEnum(nodo.get("area"), "area", Area::fromEtiqueta, errores);
		Estado estado = parsearEnumOpcional(nodo.get("estado"), "estado", Estado::fromEtiqueta, errores);
		Prioridad prioridad = parsearEnum(nodo.get("prioridad"), "prioridad", Prioridad::fromEtiqueta, errores);

		if (!errores.isEmpty()) {
			throw new ValidacionSolicitudException(errores);
		}

		return new SolicitudRequest(titulo, descripcion, area, estado, prioridad);
	}

	private static String textoRecortado(JsonNode nodo) {
		if (nodo == null || nodo.isNull()) {
			return null;
		}
		return nodo.asText().trim();
	}

	private static void validarTitulo(String titulo, List<CampoError> errores) {
		if (titulo == null || titulo.isBlank()) {
			errores.add(new CampoError("titulo", "El título es obligatorio"));
			return;
		}
		if (titulo.length() < 5 || titulo.length() > 120) {
			errores.add(new CampoError("titulo", "El título debe tener entre 5 y 120 caracteres"));
		}
	}

	private static void validarDescripcion(String descripcion, List<CampoError> errores) {
		if (descripcion == null || descripcion.isBlank()) {
			errores.add(new CampoError("descripcion", "La descripción es obligatoria"));
			return;
		}
		if (descripcion.length() < 10 || descripcion.length() > 2000) {
			errores.add(new CampoError("descripcion", "La descripción debe tener entre 10 y 2000 caracteres"));
		}
	}

	private static <T> T parsearEnum(
			JsonNode nodo,
			String campo,
			ParseadorEtiqueta<T> parseador,
			List<CampoError> errores) {
		if (nodo == null || nodo.isNull()) {
			errores.add(new CampoError(campo, "El campo es obligatorio"));
			return null;
		}
		if (!nodo.isTextual()) {
			errores.add(new CampoError(campo, "Se esperaba un texto con la etiqueta exacta"));
			return null;
		}
		try {
			return parseador.parse(nodo.asText());
		}
		catch (IllegalArgumentException ex) {
			errores.add(new CampoError(campo, ex.getMessage()));
			return null;
		}
	}

	private static <T> T parsearEnumOpcional(
			JsonNode nodo,
			String campo,
			ParseadorEtiqueta<T> parseador,
			List<CampoError> errores) {
		if (nodo == null || nodo.isNull()) {
			return null;
		}
		if (!nodo.isTextual()) {
			errores.add(new CampoError(campo, "Se esperaba un texto con la etiqueta exacta"));
			return null;
		}
		try {
			return parseador.parse(nodo.asText());
		}
		catch (IllegalArgumentException ex) {
			errores.add(new CampoError(campo, ex.getMessage()));
			return null;
		}
	}

	@FunctionalInterface
	private interface ParseadorEtiqueta<T> {

		T parse(String etiqueta);

	}

}