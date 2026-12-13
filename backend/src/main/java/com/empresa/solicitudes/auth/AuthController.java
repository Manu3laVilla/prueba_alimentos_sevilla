package com.empresa.solicitudes.auth;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.empresa.solicitudes.config.ProblemDetailHttpWriter;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;

	private final SecurityContextRepository securityContextRepository;

	private final ObjectMapper objectMapper;

	public AuthController(
			AuthenticationManager authenticationManager,
			SecurityContextRepository securityContextRepository,
			ObjectMapper objectMapper) {
		this.authenticationManager = authenticationManager;
		this.securityContextRepository = securityContextRepository;
		this.objectMapper = objectMapper;
	}

	@PostMapping("/login")
	public void login(
			@Valid @RequestBody LoginRequest body,
			HttpServletRequest request,
			HttpServletResponse response) throws IOException {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(body.email(), body.password()));
			request.getSession(true);
			request.changeSessionId();
			SecurityContext context = SecurityContextHolder.createEmptyContext();
			context.setAuthentication(authentication);
			SecurityContextHolder.setContext(context);
			securityContextRepository.saveContext(context, request, response);
			UsuarioPrincipal principal = (UsuarioPrincipal) authentication.getPrincipal();
			UsuarioSesionResponse sesion = new UsuarioSesionResponse(
					principal.getId(),
					principal.getNombre(),
					principal.getEmail());
			response.setStatus(HttpServletResponse.SC_OK);
			response.setCharacterEncoding("UTF-8");
			response.setContentType("application/json;charset=UTF-8");
			objectMapper.writeValue(response.getOutputStream(), sesion);
		}
		catch (AuthenticationException ex) {
			ProblemDetail problem = ProblemDetail.forStatusAndDetail(
					HttpStatus.UNAUTHORIZED,
					"Correo o contraseña incorrectos");
			problem.setTitle("Credenciales inválidas");
			problem.setProperty("code", "credenciales_invalidas");
			ProblemDetailHttpWriter.escribir(objectMapper, response, HttpServletResponse.SC_UNAUTHORIZED, problem);
		}
	}

	@PostMapping("/logout")
	public void logout(HttpServletRequest request, HttpServletResponse response) {
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		SecurityContextHolder.clearContext();
		securityContextRepository.saveContext(context, request, response);
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		response.setStatus(HttpServletResponse.SC_NO_CONTENT);
	}

	@GetMapping("/me")
	public UsuarioSesionResponse me(@AuthenticationPrincipal UsuarioPrincipal principal) {
		return new UsuarioSesionResponse(principal.getId(), principal.getNombre(), principal.getEmail());
	}

}