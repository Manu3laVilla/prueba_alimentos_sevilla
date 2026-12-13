package com.empresa.solicitudes.analisis;

import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ValidadorAnalisis {

	private static final int LONGITUD_MAXIMA = 200;

	private static final Set<String> CATEGORIAS_PERMITIDAS = Set.of(
			"Incidente tecnológico",
			"Solicitud financiera",
			"Gestión de personal",
			"Operación y logística",
			"Consulta general");

	public void validar(ResultadoAnalisis resultado) {
		validarTexto("categoria", resultado.categoria());
		validarTexto("impacto", resultado.impacto());
		validarTexto("accion_recomendada", resultado.accionRecomendada());
		if (resultado.area() == null) {
			throw new AnalisisInvalidoException("El área del análisis es obligatoria");
		}
		if (resultado.prioridad() == null) {
			throw new AnalisisInvalidoException("La prioridad del análisis es obligatoria");
		}
		if (!CATEGORIAS_PERMITIDAS.contains(resultado.categoria())) {
			throw new AnalisisInvalidoException("Categoría de análisis no permitida: " + resultado.categoria());
		}
	}

	private static void validarTexto(String campo, String valor) {
		if (!StringUtils.hasText(valor)) {
			throw new AnalisisInvalidoException("El campo " + campo + " no puede estar vacío");
		}
		if (valor.trim().length() > LONGITUD_MAXIMA) {
			throw new AnalisisInvalidoException("El campo " + campo + " supera los 200 caracteres");
		}
	}

}