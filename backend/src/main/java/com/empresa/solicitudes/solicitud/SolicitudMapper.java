package com.empresa.solicitudes.solicitud;

import com.empresa.solicitudes.analisis.AnalisisIa;
import com.empresa.solicitudes.solicitud.dto.CreadorResumen;
import com.empresa.solicitudes.solicitud.dto.SolicitudDetalle;
import com.empresa.solicitudes.solicitud.dto.SolicitudResumen;
import com.empresa.solicitudes.solicitud.dto.UltimoAnalisisResumen;

final class SolicitudMapper {

	private SolicitudMapper() {
	}

	static SolicitudResumen aResumen(Solicitud solicitud) {
		return new SolicitudResumen(
				solicitud.getId(),
				solicitud.getCodigo(),
				solicitud.getTitulo(),
				solicitud.getArea(),
				solicitud.getEstado(),
				solicitud.getPrioridad(),
				solicitud.getCreadoEn(),
				solicitud.getActualizadoEn());
	}

	static SolicitudDetalle aDetalle(Solicitud solicitud, AnalisisIa ultimoAnalisis) {
		return new SolicitudDetalle(
				solicitud.getId(),
				solicitud.getCodigo(),
				solicitud.getTitulo(),
				solicitud.getDescripcion(),
				solicitud.getArea(),
				solicitud.getEstado(),
				solicitud.getPrioridad(),
				new CreadorResumen(solicitud.getCreador().getId(), solicitud.getCreador().getNombre()),
				solicitud.getCreadoEn(),
				solicitud.getActualizadoEn(),
				ultimoAnalisis == null ? null : aUltimoAnalisis(ultimoAnalisis));
	}

	private static UltimoAnalisisResumen aUltimoAnalisis(AnalisisIa analisis) {
		return new UltimoAnalisisResumen(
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