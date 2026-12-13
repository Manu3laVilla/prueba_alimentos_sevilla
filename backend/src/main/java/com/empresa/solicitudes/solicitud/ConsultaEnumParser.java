package com.empresa.solicitudes.solicitud;

import com.empresa.solicitudes.common.ParametroConsultaInvalidoException;

final class ConsultaEnumParser {

	private ConsultaEnumParser() {
	}

	static Estado parsearEstadoOpcional(String valor) {
		return parsearOpcional(valor, "estado", Estado::fromEtiqueta);
	}

	static Prioridad parsearPrioridadOpcional(String valor) {
		return parsearOpcional(valor, "prioridad", Prioridad::fromEtiqueta);
	}

	static Area parsearAreaOpcional(String valor) {
		return parsearOpcional(valor, "area", Area::fromEtiqueta);
	}

	private static <T> T parsearOpcional(String valor, String nombreParametro, Parseador<T> parseador) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return parseador.parse(valor.trim());
		}
		catch (IllegalArgumentException ex) {
			throw new ParametroConsultaInvalidoException(ex.getMessage());
		}
	}

	@FunctionalInterface
	private interface Parseador<T> {

		T parse(String etiqueta);

	}

}