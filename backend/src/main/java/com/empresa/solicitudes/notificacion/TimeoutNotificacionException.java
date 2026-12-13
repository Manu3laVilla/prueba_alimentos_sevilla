package com.empresa.solicitudes.notificacion;

public class TimeoutNotificacionException extends RuntimeException {

	public static final String CODIGO = "notificaciones_timeout";

	public TimeoutNotificacionException(Throwable causa) {
		super(causa);
	}

	public String getCodigoError() {
		return CODIGO;
	}

}