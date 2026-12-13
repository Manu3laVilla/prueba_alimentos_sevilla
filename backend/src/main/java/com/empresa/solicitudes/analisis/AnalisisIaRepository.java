package com.empresa.solicitudes.analisis;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalisisIaRepository extends JpaRepository<AnalisisIa, Long> {

	boolean existsBySolicitudId(Long solicitudId);

	Optional<AnalisisIa> findFirstBySolicitudIdOrderByCreadoEnDesc(Long solicitudId);

}