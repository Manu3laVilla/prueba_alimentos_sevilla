package com.empresa.solicitudes.solicitud.dto;

import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Estado;
import com.empresa.solicitudes.solicitud.Prioridad;
import com.empresa.solicitudes.solicitud.SolicitudValidacion;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@JsonDeserialize(using = SolicitudRequestDeserializer.class)
public record SolicitudRequest(
		@NotBlank(message = "El título es obligatorio") @Size(min = 5, max = 120, message = "El título debe tener entre 5 y 120 caracteres") String titulo,
		@NotBlank(message = "La descripción es obligatoria") @Size(min = 10, max = 2000, message = "La descripción debe tener entre 10 y 2000 caracteres") String descripcion,
		@NotNull(message = "El área es obligatoria") Area area,
		@NotNull(groups = SolicitudValidacion.Actualizar.class, message = "El estado es obligatorio") Estado estado,
		@NotNull(message = "La prioridad es obligatoria") Prioridad prioridad) {

	/**
	 * Recorte defensivo si el record se construye fuera del deserializador JSON.
	 */
	public SolicitudRequest {
		titulo = titulo == null ? null : titulo.trim();
		descripcion = descripcion == null ? null : descripcion.trim();
	}

}