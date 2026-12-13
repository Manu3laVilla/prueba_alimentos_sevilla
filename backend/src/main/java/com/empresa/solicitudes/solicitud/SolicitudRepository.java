package com.empresa.solicitudes.solicitud;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

	@Query("""
			SELECT s FROM Solicitud s
			WHERE (:estado IS NULL OR s.estado = :estado)
			  AND (:prioridad IS NULL OR s.prioridad = :prioridad)
			  AND (:area IS NULL OR s.area = :area)
			ORDER BY s.creadoEn DESC
			""")
	List<Solicitud> buscarConFiltrosOpcionales(
			@Param("estado") Estado estado,
			@Param("prioridad") Prioridad prioridad,
			@Param("area") Area area);

	long countByEstado(Estado estado);

}