package com.empresa.solicitudes.analisis;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.empresa.solicitudes.analisis.dto.AnalisisResponse;

@RestController
@RequestMapping("/api/solicitudes/{solicitudId}/analisis")
public class AnalisisController {

	private final AnalisisService analisisService;

	public AnalisisController(AnalisisService analisisService) {
		this.analisisService = analisisService;
	}

	@GetMapping
	public AnalisisResponse ultimo(@PathVariable Long solicitudId) {
		return AnalisisResponse.desde(analisisService.obtenerUltimo(solicitudId));
	}

	@PostMapping
	public ResponseEntity<AnalisisResponse> generar(@PathVariable Long solicitudId) {
		AnalisisResponse respuesta = AnalisisResponse.desde(analisisService.generar(solicitudId));
		return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
	}

}