package com.empresa.solicitudes.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * Crea el directorio padre de {@code DB_PATH} antes de que Spring inicialice el {@code DataSource}.
 */
public class DatabaseDirectoryEnvironmentPostProcessor implements EnvironmentPostProcessor {

	private static final String DEFAULT_DB_PATH = "./data/solicitudes.db";

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, org.springframework.boot.SpringApplication application) {
		String dbPath = environment.getProperty("DB_PATH", DEFAULT_DB_PATH);
		Path archivo = Paths.get(dbPath).toAbsolutePath().normalize();
		Path directorioPadre = archivo.getParent();
		if (directorioPadre == null) {
			return;
		}
		try {
			Files.createDirectories(directorioPadre);
		}
		catch (IOException ex) {
			throw new IllegalStateException("No se pudo crear el directorio de la base de datos: " + directorioPadre, ex);
		}
	}

}