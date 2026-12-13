package com.empresa.solicitudes.notificacion;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.empresa.solicitudes.notificacion.dto.EnvioNotificacionItemResponse;
import com.empresa.solicitudes.notificacion.dto.EnvioNotificacionResponse;
import com.empresa.solicitudes.solicitud.Solicitud;
import com.empresa.solicitudes.solicitud.SolicitudNoEncontradaException;
import com.empresa.solicitudes.solicitud.SolicitudRepository;

@Service
public class NotificacionService {

	private final SolicitudRepository solicitudRepository;

	private final EnvioNotificacionRepository envioNotificacionRepository;

	private final NotificacionesClient notificacionesClient;

	private final TransactionTemplate transactionTemplate;

	public NotificacionService(
			SolicitudRepository solicitudRepository,
			EnvioNotificacionRepository envioNotificacionRepository,
			NotificacionesClient notificacionesClient,
			TransactionTemplate transactionTemplate) {
		this.solicitudRepository = solicitudRepository;
		this.envioNotificacionRepository = envioNotificacionRepository;
		this.notificacionesClient = notificacionesClient;
		this.transactionTemplate = transactionTemplate;
	}

	public EnvioNotificacionResponse enviar(Long solicitudId) {
		Solicitud solicitud = transactionTemplate.execute(status -> solicitudRepository.findById(solicitudId)
				.orElseThrow(() -> new SolicitudNoEncontradaException(solicitudId)));

		String codigo = solicitud.getCodigo();
		String titulo = solicitud.getTitulo();
		var prioridad = solicitud.getPrioridad();

		try {
			String notificacionId = notificacionesClient.enviar(codigo, titulo, prioridad);
			return transactionTemplate.execute(status -> registrarExito(solicitudId, notificacionId));
		}
		catch (ServicioNoDisponibleException ex) {
			throw registrarFalloYRelanzar(this, solicitudId, ex.getCodigoError(), ex);
		}
		catch (TimeoutNotificacionException ex) {
			throw registrarFalloYRelanzar(this, solicitudId, ex.getCodigoError(), ex);
		}
		catch (RespuestaInvalidaException ex) {
			throw registrarFalloYRelanzar(this, solicitudId, ex.getCodigoError(), ex);
		}
	}

	@Transactional(readOnly = true)
	public List<EnvioNotificacionItemResponse> ultimosIntentos(Long solicitudId) {
		if (!solicitudRepository.existsById(solicitudId)) {
			throw new SolicitudNoEncontradaException(solicitudId);
		}
		return envioNotificacionRepository.findTop5BySolicitudIdOrderByCreadoEnDesc(solicitudId).stream()
				.map(EnvioNotificacionItemResponse::desde)
				.toList();
	}

	private EnvioNotificacionResponse registrarExito(Long solicitudId, String notificacionId) {
		Solicitud solicitud = solicitudRepository.findById(solicitudId)
				.orElseThrow(() -> new SolicitudNoEncontradaException(solicitudId));
		Instant enviadoEn = Instant.now();
		EnvioNotificacion envio = nuevoEnvio(solicitud);
		envio.setResultado(ResultadoEnvio.RECIBIDA);
		envio.setNotificacionId(notificacionId);
		envioNotificacionRepository.save(envio);
		return new EnvioNotificacionResponse(notificacionId, "recibida", enviadoEn);
	}

	private static <E extends RuntimeException> E registrarFalloYRelanzar(
			NotificacionService self, Long solicitudId, String codigoError, E ex) {
		self.transactionTemplate.executeWithoutResult(status -> self.registrarFallo(solicitudId, codigoError));
		throw ex;
	}

	private void registrarFallo(Long solicitudId, String codigoError) {
		Solicitud solicitud = solicitudRepository.findById(solicitudId)
				.orElseThrow(() -> new SolicitudNoEncontradaException(solicitudId));
		EnvioNotificacion envio = nuevoEnvio(solicitud);
		envio.setResultado(ResultadoEnvio.FALLIDA);
		envio.setCodigoError(codigoError);
		envioNotificacionRepository.save(envio);
	}

	private static EnvioNotificacion nuevoEnvio(Solicitud solicitud) {
		EnvioNotificacion envio = new EnvioNotificacion();
		envio.setSolicitud(solicitud);
		envio.setCreadoEn(Instant.now());
		return envio;
	}

}