package com.empresa.solicitudes.solicitud;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Prioridad {

	BAJA("Baja"),
	MEDIA("Media"),
	ALTA("Alta");

	private final String etiqueta;

	Prioridad(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	@JsonValue
	public String getEtiqueta() {
		return etiqueta;
	}

	@JsonCreator
	public static Prioridad fromEtiqueta(String value) {
		if (value == null) {
			throw etiquetaInvalida(value);
		}
		for (Prioridad prioridad : values()) {
			if (prioridad.etiqueta.equals(value)) {
				return prioridad;
			}
		}
		throw etiquetaInvalida(value);
	}

	private static IllegalArgumentException etiquetaInvalida(String value) {
		return new IllegalArgumentException(
				"Prioridad inválida: '" + value + "'. Valores permitidos: Baja, Media, Alta");
	}

}