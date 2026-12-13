package com.empresa.solicitudes.analisis;

import com.empresa.solicitudes.solicitud.Area;

public interface AnalizadorSolicitudes {

	ResultadoAnalisis analizar(String titulo, String descripcion, Area areaActual);

	String version();

	String origen();

}