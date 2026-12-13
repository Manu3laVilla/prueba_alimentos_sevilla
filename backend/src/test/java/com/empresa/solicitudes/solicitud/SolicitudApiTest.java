package com.empresa.solicitudes.solicitud;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.empresa.solicitudes.support.AbstractIntegracionSpringBootTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@AutoConfigureMockMvc
class SolicitudApiTest extends AbstractIntegracionSpringBootTest {

	private static final MediaType JSON_UTF8 = MediaType.parseMediaType("application/json;charset=UTF-8");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void sinSesion_devuelve401ProblemJson() throws Exception {
		mockMvc.perform(get("/api/solicitudes"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.code").value("no_autenticado"));
	}

	@Test
	void loginCrearYObtenerDetalle_incluyeUltimoAnalisisSimulado() throws Exception {
		MockHttpSession sesion = iniciarSesion();
		long id = crearSolicitudValida(sesion);

		mockMvc.perform(get("/api/solicitudes/{id}", id).session(sesion))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ultimoAnalisis.origen").value("SIMULADO"));
	}

	@Test
	void crearConTituloCortoYPrioridadInvalida_devuelveValidacionFallida() throws Exception {
		MockHttpSession sesion = iniciarSesion();
		String cuerpo = """
				{
				  "titulo": "ab",
				  "descripcion": "Descripción suficientemente larga para la prueba",
				  "area": "Tecnología",
				  "prioridad": "Urgente"
				}
				""";
		mockMvc.perform(post("/api/solicitudes")
						.session(sesion)
						.contentType(JSON_UTF8)
						.content(cuerpo))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.code").value("validacion_fallida"))
				.andExpect(jsonPath("$.errores[?(@.campo == 'titulo')]").exists())
				.andExpect(jsonPath("$.errores[?(@.campo == 'prioridad')]").exists());
	}

	@Test
	void listarConEstadoPendiente_soloDevuelvePendientes() throws Exception {
		MockHttpSession sesion = iniciarSesion();
		mockMvc.perform(get("/api/solicitudes").param("estado", "Pendiente").session(sesion))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[*].estado", everyItem(is("Pendiente"))));
	}

	@Test
	void actualizar_devuelve200() throws Exception {
		MockHttpSession sesion = iniciarSesion();
		long id = crearSolicitudValida(sesion);
		String cuerpo = """
				{
				  "titulo": "Solicitud actualizada en prueba",
				  "descripcion": "Descripción actualizada con longitud suficiente",
				  "area": "Finanzas",
				  "estado": "En curso",
				  "prioridad": "Alta"
				}
				""";
		mockMvc.perform(put("/api/solicitudes/{id}", id)
						.session(sesion)
						.contentType(JSON_UTF8)
						.content(cuerpo))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("En curso"))
				.andExpect(jsonPath("$.prioridad").value("Alta"));
	}

	@Test
	void eliminar_devuelve204YLuego404() throws Exception {
		MockHttpSession sesion = iniciarSesion();
		long id = crearSolicitudValida(sesion);

		mockMvc.perform(delete("/api/solicitudes/{id}", id).session(sesion))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/solicitudes/{id}", id).session(sesion))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("solicitud_no_encontrada"));
	}

	private MockHttpSession iniciarSesion() throws Exception {
		String login = """
				{"email":"%s","password":"%s"}
				""".formatted(DEMO_EMAIL, DEMO_PASSWORD);
		MvcResult resultado = mockMvc.perform(post("/api/auth/login")
						.contentType(JSON_UTF8)
						.content(login))
				.andExpect(status().isOk())
				.andReturn();
		return (MockHttpSession) resultado.getRequest().getSession();
	}

	private long crearSolicitudValida(MockHttpSession sesion) throws Exception {
		String cuerpo = """
				{
				  "titulo": "Solicitud de prueba de integración",
				  "descripcion": "Descripción con más de diez caracteres para validar",
				  "area": "Tecnología",
				  "prioridad": "Media"
				}
				""";
		MvcResult resultado = mockMvc.perform(post("/api/solicitudes")
						.session(sesion)
						.contentType(JSON_UTF8)
						.content(cuerpo))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andReturn();
		JsonNode respuesta = objectMapper.readTree(resultado.getResponse().getContentAsString());
		return respuesta.get("id").asLong();
	}

}