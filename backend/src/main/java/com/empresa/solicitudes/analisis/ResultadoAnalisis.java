package com.empresa.solicitudes.analisis;

import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Prioridad;
import com.fasterxml.jackson.annotation.JsonProperty;

public record ResultadoAnalisis(
		String categoria,
		Area area,
		Prioridad prioridad,
		String impacto,
		@JsonProperty("accion_recomendada") String accionRecomendada) {
}