package com.empresa.solicitudes.notificacion;

import java.time.Instant;

import com.empresa.solicitudes.solicitud.Solicitud;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "envios_notificacion")
public class EnvioNotificacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "solicitud_id", nullable = false)
	private Solicitud solicitud;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ResultadoEnvio resultado;

	@Column(name = "notificacion_id")
	private String notificacionId;

	@Column(name = "codigo_error")
	private String codigoError;

	@Column(name = "creado_en", nullable = false)
	private Instant creadoEn;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Solicitud getSolicitud() {
		return solicitud;
	}

	public void setSolicitud(Solicitud solicitud) {
		this.solicitud = solicitud;
	}

	public ResultadoEnvio getResultado() {
		return resultado;
	}

	public void setResultado(ResultadoEnvio resultado) {
		this.resultado = resultado;
	}

	public String getNotificacionId() {
		return notificacionId;
	}

	public void setNotificacionId(String notificacionId) {
		this.notificacionId = notificacionId;
	}

	public String getCodigoError() {
		return codigoError;
	}

	public void setCodigoError(String codigoError) {
		this.codigoError = codigoError;
	}

	public Instant getCreadoEn() {
		return creadoEn;
	}

	public void setCreadoEn(Instant creadoEn) {
		this.creadoEn = creadoEn;
	}

}