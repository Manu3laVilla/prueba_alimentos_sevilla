package com.empresa.solicitudes.analisis.dto;

import java.time.Instant;

import com.empresa.solicitudes.analisis.AnalisisIa;
import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Prioridad;
import com.fasterxml.jackson.annotation.JsonProperty;

public record AnalisisResponse(
		String categoria,
		Area area,
		Prioridad prioridad,
		String impacto,
		@JsonProperty("accion_recomendada") String accionRecomendada,
		String origen,
		@JsonProperty("version_analizador") String versionAnalizador,
		Instant creadoEn) {

	public static AnalisisResponse desde(AnalisisIa analisis) {
		return new AnalisisResponse(
				analisis.getCategoria(),
				analisis.getArea(),
				analisis.getPrioridad(),
				analisis.getImpacto(),
				analisis.getAccionRecomendada(),
				analisis.getOrigen().name(),
				analisis.getVersionAnalizador(),
				analisis.getCreadoEn());
	}

}