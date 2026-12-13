package com.empresa.solicitudes.solicitud.dto;

import java.time.Instant;

import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Prioridad;
import com.fasterxml.jackson.annotation.JsonProperty;

public record UltimoAnalisisResumen(
		String categoria,
		Area area,
		Prioridad prioridad,
		String impacto,
		@JsonProperty("accion_recomendada") String accionRecomendada,
		String origen,
		@JsonProperty("version_analizador") String versionAnalizador,
		Instant creadoEn) {
}