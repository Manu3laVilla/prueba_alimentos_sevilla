package com.empresa.solicitudes.solicitud;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.empresa.solicitudes.analisis.AnalisisService;

import com.empresa.solicitudes.analisis.AnalisisIa;
import com.empresa.solicitudes.analisis.AnalisisIaRepository;
import com.empresa.solicitudes.auth.UsuarioPrincipal;
import com.empresa.solicitudes.solicitud.dto.ResumenIndicadores;
import com.empresa.solicitudes.solicitud.dto.SolicitudDetalle;
import com.empresa.solicitudes.solicitud.dto.SolicitudRequest;
import com.empresa.solicitudes.solicitud.dto.SolicitudResumen;
import com.empresa.solicitudes.usuario.Usuario;
import com.empresa.solicitudes.usuario.UsuarioRepository;

@Service
public class SolicitudService {

	private static final Logger log = LoggerFactory.getLogger(SolicitudService.class);

	private final SolicitudRepository solicitudRepository;

	private final UsuarioRepository usuarioRepository;

	private final AnalisisIaRepository analisisIaRepository;

	private final AnalisisService analisisService;

	public SolicitudService(
			SolicitudRepository solicitudRepository,
			UsuarioRepository usuarioRepository,
			AnalisisIaRepository analisisIaRepository,
			AnalisisService analisisService) {
		this.solicitudRepository = solicitudRepository;
		this.usuarioRepository = usuarioRepository;
		this.analisisIaRepository = analisisIaRepository;
		this.analisisService = analisisService;
	}

	@Transactional
	public SolicitudResumen crear(SolicitudRequest request, UsuarioPrincipal creadorAutenticado) {
		Usuario creador = usuarioRepository.findById(creadorAutenticado.getId())
				.orElseThrow(() -> new IllegalStateException("Usuario autenticado no encontrado"));
		Solicitud solicitud = new Solicitud();
		aplicarCampos(request, solicitud);
		solicitud.setEstado(request.estado() != null ? request.estado() : Estado.PENDIENTE);
		solicitud.setCreador(creador);
		Solicitud guardada = solicitudRepository.save(solicitud);
		try {
			analisisService.generar(guardada);
		}
		catch (RuntimeException ex) {
			log.warn("No se pudo generar el análisis inicial para la solicitud id={}", guardada.getId());
		}
		return SolicitudMapper.aResumen(guardada);
	}

	@Transactional(readOnly = true)
	public List<SolicitudResumen> listar(Estado estado, Prioridad prioridad, Area area) {
		return solicitudRepository.buscarConFiltrosOpcionales(estado, prioridad, area).stream()
				.map(SolicitudMapper::aResumen)
				.toList();
	}

	@Transactional(readOnly = true)
	public SolicitudDetalle obtener(Long id) {
		Solicitud solicitud = buscarEntidad(id);
		AnalisisIa ultimo = analisisIaRepository.findFirstBySolicitudIdOrderByCreadoEnDesc(id).orElse(null);
		return SolicitudMapper.aDetalle(solicitud, ultimo);
	}

	@Transactional
	public SolicitudResumen actualizar(Long id, SolicitudRequest request) {
		Solicitud solicitud = buscarEntidad(id);
		aplicarCampos(request, solicitud);
		solicitud.setEstado(request.estado());
		return SolicitudMapper.aResumen(solicitudRepository.save(solicitud));
	}

	@Transactional
	public void eliminar(Long id) {
		if (!solicitudRepository.existsById(id)) {
			throw new SolicitudNoEncontradaException(id);
		}
		solicitudRepository.deleteById(id);
	}

	@Transactional(readOnly = true)
	public ResumenIndicadores resumen() {
		long total = solicitudRepository.count();
		long pendientes = solicitudRepository.countByEstado(Estado.PENDIENTE);
		return new ResumenIndicadores(total, pendientes);
	}

	private Solicitud buscarEntidad(Long id) {
		return solicitudRepository.findById(id)
				.orElseThrow(() -> new SolicitudNoEncontradaException(id));
	}

	private static void aplicarCampos(SolicitudRequest request, Solicitud solicitud) {
		solicitud.setTitulo(request.titulo());
		solicitud.setDescripcion(request.descripcion());
		solicitud.setArea(request.area());
		solicitud.setPrioridad(request.prioridad());
	}

}