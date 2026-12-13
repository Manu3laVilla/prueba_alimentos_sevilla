package com.empresa.solicitudes.notificacion;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.empresa.solicitudes.notificacion.dto.EnvioNotificacionItemResponse;
import com.empresa.solicitudes.notificacion.dto.EnvioNotificacionResponse;

@RestController
@RequestMapping("/api/solicitudes/{solicitudId}/notificaciones")
public class NotificacionController {

	private final NotificacionService notificacionService;

	public NotificacionController(NotificacionService notificacionService) {
		this.notificacionService = notificacionService;
	}

	@PostMapping
	public ResponseEntity<EnvioNotificacionResponse> enviar(@PathVariable Long solicitudId) {
		EnvioNotificacionResponse respuesta = notificacionService.enviar(solicitudId);
		return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
	}

	@GetMapping
	public List<EnvioNotificacionItemResponse> ultimosIntentos(@PathVariable Long solicitudId) {
		return notificacionService.ultimosIntentos(solicitudId);
	}

}