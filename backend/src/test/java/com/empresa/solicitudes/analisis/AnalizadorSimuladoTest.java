package com.empresa.solicitudes.analisis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Prioridad;

class AnalizadorSimuladoTest {

	private AnalizadorSimulado analizador;

	@BeforeEach
	void setUp() {
		analizador = new AnalizadorSimulado();
	}

	@Test
	void salidaDelEjemploDelEnunciado() {
		ResultadoAnalisis resultado = analizador.analizar(
				"Error de facturación",
				"Los clientes no pueden descargar sus facturas desde el portal",
				Area.TECNOLOGIA);

		assertEquals("Incidente tecnológico", resultado.categoria());
		assertEquals(Area.TECNOLOGIA, resultado.area());
		assertEquals(Prioridad.ALTA, resultado.prioridad());
		assertEquals("Operación comercial", resultado.impacto());
		assertEquals("Revisar el servicio de facturación", resultado.accionRecomendada());
	}

	@Test
	void categoriaFinanciera() {
		ResultadoAnalisis resultado = analizador.analizar(
				"Solicitud de pago",
				"Necesitamos autorizar un reembolso del periodo anterior",
				Area.OPERACIONES);

		assertEquals("Solicitud financiera", resultado.categoria());
		assertEquals(Area.FINANZAS, resultado.area());
	}

	@Test
	void categoriaPersonal() {
		ResultadoAnalisis resultado = analizador.analizar(
				"Permiso especial",
				"Consulta por vacaciones del próximo mes",
				Area.TECNOLOGIA);

		assertEquals("Gestión de personal", resultado.categoria());
		assertEquals(Area.RECURSOS_HUMANOS, resultado.area());
	}

	@Test
	void categoriaOperaciones() {
		ResultadoAnalisis resultado = analizador.analizar(
				"Retraso de proveedor",
				"El inventario no coincide con la entrega programada",
				Area.FINANZAS);

		assertEquals("Operación y logística", resultado.categoria());
		assertEquals(Area.OPERACIONES, resultado.area());
	}

	@Test
	void reglaPorDefectoConservaAreaActual() {
		ResultadoAnalisis resultado = analizador.analizar(
				"Consulta general",
				"Texto neutro sin palabras clave específicas",
				Area.FINANZAS);

		assertEquals("Consulta general", resultado.categoria());
		assertEquals(Area.FINANZAS, resultado.area());
		assertEquals(Prioridad.BAJA, resultado.prioridad());
	}

	@Test
	void esDeterminista() {
		ResultadoAnalisis uno = analizador.analizar("Error", "Falla del portal", Area.TECNOLOGIA);
		ResultadoAnalisis dos = analizador.analizar("Error", "Falla del portal", Area.TECNOLOGIA);
		assertEquals(uno, dos);
	}

	@Test
	void temaDelTituloTienePrioridad() {
		ResultadoAnalisis resultado = analizador.analizar(
				"Falla en impresora del piso 3",
				"La impresora no responde desde esta mañana y hay facturas pendientes por imprimir.",
				Area.TECNOLOGIA);

		assertEquals("Incidente tecnológico", resultado.categoria());
		assertEquals(Area.TECNOLOGIA, resultado.area());
		assertEquals(Prioridad.ALTA, resultado.prioridad());
		assertEquals("Operación comercial", resultado.impacto());
		assertEquals("Revisar el servicio de impresión", resultado.accionRecomendada());
	}

	@Test
	void temaSeBuscaEnDescripcionSiTituloNoLoTiene() {
		ResultadoAnalisis resultado = analizador.analizar(
				"Error en el sistema",
				"No llegan los correos a los clientes",
				Area.TECNOLOGIA);

		assertEquals("Revisar el servicio de correo", resultado.accionRecomendada());
	}

	@Test
	void redNoCoincideDentroDeCredito() {
		ResultadoAnalisis resultado = analizador.analizar(
				"Línea de crédito",
				"Información sobre credito interno",
				Area.FINANZAS);

		assertNotEquals("Incidente tecnológico", resultado.categoria());
		assertEquals("Consulta general", resultado.categoria());
	}

}