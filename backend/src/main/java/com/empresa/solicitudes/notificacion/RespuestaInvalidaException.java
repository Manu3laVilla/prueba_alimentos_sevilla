package com.empresa.solicitudes.notificacion;

public class RespuestaInvalidaException extends RuntimeException {

	public static final String CODIGO = "notificaciones_respuesta_invalida";

	public RespuestaInvalidaException(String mensaje) {
		super(mensaje);
	}

	public RespuestaInvalidaException(Throwable causa) {
		super(causa);
	}

	public String getCodigoError() {
		return CODIGO;
	}

}