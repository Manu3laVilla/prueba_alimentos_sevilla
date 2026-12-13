package com.empresa.solicitudes.solicitud.dto;

import java.time.Instant;

import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Estado;
import com.empresa.solicitudes.solicitud.Prioridad;

public record SolicitudDetalle(
		Long id,
		String codigo,
		String titulo,
		String descripcion,
		Area area,
		Estado estado,
		Prioridad prioridad,
		CreadorResumen creador,
		Instant creadoEn,
		Instant actualizadoEn,
		UltimoAnalisisResumen ultimoAnalisis) {
}