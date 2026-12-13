package com.empresa.solicitudes.notificacion.dto;

import java.time.Instant;

import com.empresa.solicitudes.notificacion.EnvioNotificacion;
import com.empresa.solicitudes.notificacion.ResultadoEnvio;

public record EnvioNotificacionItemResponse(
		ResultadoEnvio resultado,
		String notificacionId,
		String codigoError,
		Instant creadoEn) {

	public static EnvioNotificacionItemResponse desde(EnvioNotificacion envio) {
		return new EnvioNotificacionItemResponse(
				envio.getResultado(),
				envio.getNotificacionId(),
				envio.getCodigoError(),
				envio.getCreadoEn());
	}

}