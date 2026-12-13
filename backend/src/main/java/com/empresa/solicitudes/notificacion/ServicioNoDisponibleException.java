package com.empresa.solicitudes.notificacion;

public class ServicioNoDisponibleException extends RuntimeException {

	public static final String CODIGO = "notificaciones_no_disponible";

	public ServicioNoDisponibleException(Throwable causa) {
		super(causa);
	}

	public String getCodigoError() {
		return CODIGO;
	}

}