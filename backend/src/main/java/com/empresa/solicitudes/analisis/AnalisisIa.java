package com.empresa.solicitudes.analisis;

import java.time.Instant;

import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Prioridad;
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
@Table(name = "analisis_ia")
public class AnalisisIa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "solicitud_id", nullable = false)
	private Solicitud solicitud;

	@Column(nullable = false)
	private String categoria;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Area area;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Prioridad prioridad;

	@Column(nullable = false)
	private String impacto;

	@Column(name = "accion_recomendada", nullable = false)
	private String accionRecomendada;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OrigenAnalisis origen;

	@Column(name = "version_analizador", nullable = false)
	private String versionAnalizador;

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

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public Area getArea() {
		return area;
	}

	public void setArea(Area area) {
		this.area = area;
	}

	public Prioridad getPrioridad() {
		return prioridad;
	}

	public void setPrioridad(Prioridad prioridad) {
		this.prioridad = prioridad;
	}

	public String getImpacto() {
		return impacto;
	}

	public void setImpacto(String impacto) {
		this.impacto = impacto;
	}

	public String getAccionRecomendada() {
		return accionRecomendada;
	}

	public void setAccionRecomendada(String accionRecomendada) {
		this.accionRecomendada = accionRecomendada;
	}

	public OrigenAnalisis getOrigen() {
		return origen;
	}

	public void setOrigen(OrigenAnalisis origen) {
		this.origen = origen;
	}

	public String getVersionAnalizador() {
		return versionAnalizador;
	}

	public void setVersionAnalizador(String versionAnalizador) {
		this.versionAnalizador = versionAnalizador;
	}

	public Instant getCreadoEn() {
		return creadoEn;
	}

	public void setCreadoEn(Instant creadoEn) {
		this.creadoEn = creadoEn;
	}

}