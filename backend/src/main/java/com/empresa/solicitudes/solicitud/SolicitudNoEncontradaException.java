package com.empresa.solicitudes.solicitud;

public class SolicitudNoEncontradaException extends RuntimeException {

	private final Long id;

	public SolicitudNoEncontradaException(Long id) {
		super("Solicitud no encontrada: " + id);
		this.id = id;
	}

	public Long getId() {
		return id;
	}

}