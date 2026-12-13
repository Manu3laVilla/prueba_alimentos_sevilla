package com.empresa.solicitudes.analisis;

public class AnalisisNoEncontradoException extends RuntimeException {

	public AnalisisNoEncontradoException(Long solicitudId) {
		super("No hay análisis para la solicitud " + solicitudId);
	}

}