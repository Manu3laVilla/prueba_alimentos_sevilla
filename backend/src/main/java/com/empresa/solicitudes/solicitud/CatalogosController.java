package com.empresa.solicitudes.solicitud;

import java.util.Arrays;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.empresa.solicitudes.solicitud.dto.CatalogosResponse;

@RestController
@RequestMapping("/api")
public class CatalogosController {

	@GetMapping("/catalogos")
	public CatalogosResponse catalogos() {
		return new CatalogosResponse(
				Arrays.stream(Area.values()).map(Area::getEtiqueta).toList(),
				Arrays.stream(Estado.values()).map(Estado::getEtiqueta).toList(),
				Arrays.stream(Prioridad.values()).map(Prioridad::getEtiqueta).toList());
	}

}