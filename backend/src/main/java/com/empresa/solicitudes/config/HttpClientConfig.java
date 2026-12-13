package com.empresa.solicitudes.config;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfig {

	@Bean(name = "notificacionesRestClient")
	RestClient notificacionesRestClient(
			@Value("${notificaciones.url}") String baseUrl,
			@Value("${notificaciones.connect-timeout-ms}") long connectTimeoutMs,
			@Value("${notificaciones.read-timeout-ms}") long readTimeoutMs) {
		HttpClient httpClient = HttpClient.newBuilder()
				.connectTimeout(Duration.ofMillis(connectTimeoutMs))
				.build();
		JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
		factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
		return RestClient.builder()
				.baseUrl(baseUrl)
				.requestFactory(factory)
				.build();
	}

}