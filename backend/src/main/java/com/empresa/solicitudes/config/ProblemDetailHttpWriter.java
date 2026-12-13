package com.empresa.solicitudes.config;

import java.io.IOException;

import org.springframework.http.ProblemDetail;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

public final class ProblemDetailHttpWriter {

	private ProblemDetailHttpWriter() {
	}

	public static void escribir(ObjectMapper objectMapper, HttpServletResponse response, int status, ProblemDetail problem)
			throws IOException {
		response.setStatus(status);
		response.setCharacterEncoding("UTF-8");
		response.setContentType("application/problem+json;charset=UTF-8");
		objectMapper.writeValue(response.getOutputStream(), problem);
	}

}