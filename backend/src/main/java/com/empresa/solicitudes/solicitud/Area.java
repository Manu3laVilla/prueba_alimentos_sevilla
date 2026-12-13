package com.empresa.solicitudes.solicitud;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Area {

	TECNOLOGIA("Tecnología"),
	FINANZAS("Finanzas"),
	RECURSOS_HUMANOS("Recursos Humanos"),
	OPERACIONES("Operaciones");

	private final String etiqueta;

	Area(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	@JsonValue
	public String getEtiqueta() {
		return etiqueta;
	}

	@JsonCreator
	public static Area fromEtiqueta(String value) {
		if (value == null) {
			throw etiquetaInvalida(value);
		}
		for (Area area : values()) {
			if (area.etiqueta.equals(value)) {
				return area;
			}
		}
		throw etiquetaInvalida(value);
	}

	private static IllegalArgumentException etiquetaInvalida(String value) {
		return new IllegalArgumentException(
				"Área inválida: '" + value + "'. Valores permitidos: Tecnología, Finanzas, Recursos Humanos, Operaciones");
	}

}