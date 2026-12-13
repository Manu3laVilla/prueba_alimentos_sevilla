package com.empresa.solicitudes.analisis;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Prioridad;

class ValidadorAnalisisTest {

	private ValidadorAnalisis validador;

	@BeforeEach
	void setUp() {
		validador = new ValidadorAnalisis();
	}

	@Test
	void rechazaCategoriaFueraDeLista() {
		ResultadoAnalisis invalido = new ResultadoAnalisis(
				"Categoría inventada",
				Area.TECNOLOGIA,
				Prioridad.MEDIA,
				"Operación interna crítica",
				"Acción");

		assertThrows(AnalisisInvalidoException.class, () -> validador.validar(invalido));
	}

	@Test
	void rechazaCampoVacio() {
		ResultadoAnalisis invalido = new ResultadoAnalisis(
				"Incidente tecnológico",
				Area.TECNOLOGIA,
				Prioridad.MEDIA,
				"   ",
				"Acción válida");

		assertThrows(AnalisisInvalidoException.class, () -> validador.validar(invalido));
	}

}