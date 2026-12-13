package com.empresa.solicitudes.solicitud;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Estado {

	PENDIENTE("Pendiente"),
	EN_CURSO("En curso"),
	RESUELTA("Resuelta");

	private final String etiqueta;

	Estado(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	@JsonValue
	public String getEtiqueta() {
		return etiqueta;
	}

	@JsonCreator
	public static Estado fromEtiqueta(String value) {
		if (value == null) {
			throw etiquetaInvalida(value);
		}
		for (Estado estado : values()) {
			if (estado.etiqueta.equals(value)) {
				return estado;
			}
		}
		throw etiquetaInvalida(value);
	}

	private static IllegalArgumentException etiquetaInvalida(String value) {
		return new IllegalArgumentException(
				"Estado inválido: '" + value + "'. Valores permitidos: Pendiente, En curso, Resuelta");
	}

}