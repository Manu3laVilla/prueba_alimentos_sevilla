package com.empresa.solicitudes.analisis;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.empresa.solicitudes.solicitud.Solicitud;
import com.empresa.solicitudes.solicitud.SolicitudNoEncontradaException;
import com.empresa.solicitudes.solicitud.SolicitudRepository;

@Service
public class AnalisisService {

	private final SolicitudRepository solicitudRepository;

	private final AnalisisIaRepository analisisIaRepository;

	private final AnalizadorSolicitudes analizadorSolicitudes;

	private final ValidadorAnalisis validadorAnalisis;

	public AnalisisService(
			SolicitudRepository solicitudRepository,
			AnalisisIaRepository analisisIaRepository,
			AnalizadorSolicitudes analizadorSolicitudes,
			ValidadorAnalisis validadorAnalisis) {
		this.solicitudRepository = solicitudRepository;
		this.analisisIaRepository = analisisIaRepository;
		this.analizadorSolicitudes = analizadorSolicitudes;
		this.validadorAnalisis = validadorAnalisis;
	}

	@Transactional
	public AnalisisIa generar(Long solicitudId) {
		Solicitud solicitud = solicitudRepository.findById(solicitudId)
				.orElseThrow(() -> new SolicitudNoEncontradaException(solicitudId));
		return generar(solicitud);
	}

	@Transactional
	public AnalisisIa generar(Solicitud solicitud) {
		ResultadoAnalisis resultado = analizadorSolicitudes.analizar(
				solicitud.getTitulo(),
				solicitud.getDescripcion(),
				solicitud.getArea());
		validadorAnalisis.validar(resultado);
		AnalisisIa analisis = new AnalisisIa();
		analisis.setSolicitud(solicitud);
		analisis.setCategoria(resultado.categoria());
		analisis.setArea(resultado.area());
		analisis.setPrioridad(resultado.prioridad());
		analisis.setImpacto(resultado.impacto());
		analisis.setAccionRecomendada(resultado.accionRecomendada());
		analisis.setOrigen(OrigenAnalisis.SIMULADO);
		analisis.setVersionAnalizador(analizadorSolicitudes.version());
		analisis.setCreadoEn(Instant.now());
		return analisisIaRepository.save(analisis);
	}

	@Transactional(readOnly = true)
	public AnalisisIa obtenerUltimo(Long solicitudId) {
		if (!solicitudRepository.existsById(solicitudId)) {
			throw new SolicitudNoEncontradaException(solicitudId);
		}
		return analisisIaRepository.findFirstBySolicitudIdOrderByCreadoEnDesc(solicitudId)
				.orElseThrow(() -> new AnalisisNoEncontradoException(solicitudId));
	}

}