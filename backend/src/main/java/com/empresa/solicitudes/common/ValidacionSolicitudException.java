package com.empresa.solicitudes.common;

import java.util.List;

public class ValidacionSolicitudException extends RuntimeException {

	private final List<CampoError> errores;

	public ValidacionSolicitudException(List<CampoError> errores) {
		super("Validación fallida");
		this.errores = List.copyOf(errores);
	}

	public List<CampoError> getErrores() {
		return errores;
	}

}