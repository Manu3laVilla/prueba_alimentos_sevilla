package com.empresa.solicitudes.solicitud.dto;

import java.util.List;

public record CatalogosResponse(List<String> areas, List<String> estados, List<String> prioridades) {
}