package com.empresa.solicitudes.notificacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EnvioNotificacionRepository extends JpaRepository<EnvioNotificacion, Long> {

	List<EnvioNotificacion> findTop5BySolicitudIdOrderByCreadoEnDesc(Long solicitudId);

}