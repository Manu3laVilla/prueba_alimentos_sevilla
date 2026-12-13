package com.empresa.solicitudes.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Contexto Spring aislado: SQLite en directorio temporal y credenciales de prueba
 * (sin depender del {@code .env} del monorepo).
 */
@SpringBootTest
public abstract class AbstractIntegracionSpringBootTest {

	public static final String DEMO_EMAIL = "api-test@empresa.test";

	public static final String DEMO_PASSWORD = "clave-prueba-api-9";

	@DynamicPropertySource
	static void propiedadesIntegracion(DynamicPropertyRegistry registry) throws IOException {
		Path directorio = Files.createTempDirectory("solicitudes-it-");
		Path archivoBd = directorio.resolve("solicitudes.db");
		String jdbcUrl = "jdbc:sqlite:" + archivoBd.toAbsolutePath() + "?foreign_keys=true";
		registry.add("spring.datasource.url", () -> jdbcUrl);
		registry.add("DB_PATH", archivoBd.toAbsolutePath()::toString);
		registry.add("spring.config.import", () -> "");
		registry.add("demo.email", () -> DEMO_EMAIL);
		registry.add("demo.nombre", () -> "Usuario API Test");
		registry.add("demo.password", () -> DEMO_PASSWORD);
		registry.add("notificaciones.url", () -> "http://127.0.0.1:1");
	}

}