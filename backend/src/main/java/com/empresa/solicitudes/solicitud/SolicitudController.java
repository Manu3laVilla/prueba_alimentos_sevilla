package com.empresa.solicitudes.solicitud;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.empresa.solicitudes.auth.UsuarioPrincipal;
import com.empresa.solicitudes.solicitud.dto.ResumenIndicadores;
import com.empresa.solicitudes.solicitud.dto.SolicitudDetalle;
import com.empresa.solicitudes.solicitud.dto.SolicitudRequest;
import com.empresa.solicitudes.solicitud.dto.SolicitudResumen;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

	private final SolicitudService solicitudService;

	public SolicitudController(SolicitudService solicitudService) {
		this.solicitudService = solicitudService;
	}

	@GetMapping("/resumen")
	public ResumenIndicadores resumen() {
		return solicitudService.resumen();
	}

	@GetMapping
	public List<SolicitudResumen> listar(
			@RequestParam(required = false) String estado,
			@RequestParam(required = false) String prioridad,
			@RequestParam(required = false) String area) {
		return solicitudService.listar(
				ConsultaEnumParser.parsearEstadoOpcional(estado),
				ConsultaEnumParser.parsearPrioridadOpcional(prioridad),
				ConsultaEnumParser.parsearAreaOpcional(area));
	}

	@GetMapping("/{id}")
	public SolicitudDetalle obtener(@PathVariable Long id) {
		return solicitudService.obtener(id);
	}

	@PostMapping
	public ResponseEntity<SolicitudResumen> crear(
			@Valid @RequestBody SolicitudRequest request,
			@AuthenticationPrincipal UsuarioPrincipal creador) {
		SolicitudResumen creada = solicitudService.crear(request, creador);
		URI ubicacion = ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/api/solicitudes/{id}")
				.buildAndExpand(creada.id())
				.toUri();
		return ResponseEntity.created(ubicacion).body(creada);
	}

	@PutMapping("/{id}")
	public SolicitudResumen actualizar(
			@PathVariable Long id,
			@Validated({ SolicitudValidacion.Actualizar.class, jakarta.validation.groups.Default.class })
			@RequestBody SolicitudRequest request) {
		return solicitudService.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		solicitudService.eliminar(id);
		return ResponseEntity.noContent().build();
	}

}