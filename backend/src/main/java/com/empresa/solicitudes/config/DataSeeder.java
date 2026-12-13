package com.empresa.solicitudes.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.empresa.solicitudes.analisis.AnalisisIaRepository;
import com.empresa.solicitudes.analisis.AnalisisService;
import com.empresa.solicitudes.solicitud.Solicitud;
import com.empresa.solicitudes.solicitud.SolicitudRepository;
import com.empresa.solicitudes.usuario.Usuario;
import com.empresa.solicitudes.usuario.UsuarioRepository;

@Component
public class DataSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

	private final UsuarioRepository usuarioRepository;

	private final SolicitudRepository solicitudRepository;

	private final PasswordEncoder passwordEncoder;

	private final DataSource dataSource;

	private final AnalisisIaRepository analisisIaRepository;

	private final AnalisisService analisisService;

	private final String demoEmail;

	private final String demoNombre;

	private final String demoPassword;

	public DataSeeder(
			UsuarioRepository usuarioRepository,
			SolicitudRepository solicitudRepository,
			PasswordEncoder passwordEncoder,
			DataSource dataSource,
			AnalisisIaRepository analisisIaRepository,
			AnalisisService analisisService,
			@Value("${demo.email}") String demoEmail,
			@Value("${demo.nombre}") String demoNombre,
			@Value("${demo.password}") String demoPassword) {
		this.usuarioRepository = usuarioRepository;
		this.solicitudRepository = solicitudRepository;
		this.passwordEncoder = passwordEncoder;
		this.dataSource = dataSource;
		this.analisisIaRepository = analisisIaRepository;
		this.analisisService = analisisService;
		this.demoEmail = demoEmail;
		this.demoNombre = demoNombre;
		this.demoPassword = demoPassword;
	}

	@Override
	public void run(ApplicationArguments args) {
		validarConfiguracionDemo();
		asegurarUsuarioDemo();
		sembrarSolicitudesSiVacio();
		generarAnalisisFaltantes();
	}

	private void validarConfiguracionDemo() {
		if (!StringUtils.hasText(demoEmail) || !StringUtils.hasText(demoPassword)) {
			throw new IllegalStateException(
					"Configura DEMO_USER_EMAIL y DEMO_USER_PASSWORD en .env (ver .env.example)");
		}
	}

	private void asegurarUsuarioDemo() {
		if (usuarioRepository.findByEmail(demoEmail).isPresent()) {
			return;
		}
		Usuario usuario = new Usuario();
		usuario.setNombre(demoNombre);
		usuario.setEmail(demoEmail);
		usuario.setPasswordHash(passwordEncoder.encode(demoPassword));
		usuarioRepository.save(usuario);
	}

	private void sembrarSolicitudesSiVacio() {
		if (solicitudRepository.count() > 0) {
			return;
		}
		ResourceDatabasePopulator populator = new ResourceDatabasePopulator(
				new ClassPathResource("db/seed/datos_iniciales.sql"));
		populator.execute(dataSource);
	}

	private void generarAnalisisFaltantes() {
		for (Solicitud solicitud : solicitudRepository.findAll()) {
			if (analisisIaRepository.existsBySolicitudId(solicitud.getId())) {
				continue;
			}
			try {
				analisisService.generar(solicitud);
			}
			catch (RuntimeException ex) {
				log.warn("No se pudo generar el análisis para la solicitud id={}", solicitud.getId());
			}
		}
	}

}