package com.empresa.solicitudes.solicitud.dto;

import java.time.Instant;

import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Estado;
import com.empresa.solicitudes.solicitud.Prioridad;

public record SolicitudResumen(
		Long id,
		String codigo,
		String titulo,
		Area area,
		Estado estado,
		Prioridad prioridad,
		Instant creadoEn,
		Instant actualizadoEn) {
}