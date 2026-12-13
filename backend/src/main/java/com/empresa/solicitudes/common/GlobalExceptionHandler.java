package com.empresa.solicitudes.common;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.empresa.solicitudes.analisis.AnalisisNoEncontradoException;
import com.empresa.solicitudes.notificacion.RespuestaInvalidaException;
import com.empresa.solicitudes.notificacion.ServicioNoDisponibleException;
import com.empresa.solicitudes.notificacion.TimeoutNotificacionException;
import com.empresa.solicitudes.solicitud.SolicitudNoEncontradaException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ProblemDetail> validacionBean(MethodArgumentNotValidException ex) {
		List<CampoError> errores = ex.getBindingResult().getFieldErrors().stream()
				.map(GlobalExceptionHandler::aCampoError)
				.toList();
		return respuestaValidacion(errores);
	}

	@ExceptionHandler(ValidacionSolicitudException.class)
	public ResponseEntity<ProblemDetail> validacionSolicitud(ValidacionSolicitudException ex) {
		return respuestaValidacion(ex.getErrores());
	}

	@ExceptionHandler(ParametroConsultaInvalidoException.class)
	public ResponseEntity<ProblemDetail> parametroConsulta(ParametroConsultaInvalidoException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problem.setTitle("Parámetro inválido");
		problem.setProperty("code", "validacion_fallida");
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.header("Content-Type", "application/problem+json;charset=UTF-8")
				.body(problem);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ProblemDetail> cuerpoJsonInvalido(HttpMessageNotReadableException ex) {
		ValidacionSolicitudException validacion = buscarValidacionSolicitud(ex);
		if (validacion != null) {
			return validacionSolicitud(validacion);
		}
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST,
				"El cuerpo JSON no es válido o no se puede interpretar");
		problem.setTitle("Solicitud incorrecta");
		problem.setProperty("code", "validacion_fallida");
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.header("Content-Type", "application/problem+json;charset=UTF-8")
				.body(problem);
	}

	@ExceptionHandler(AnalisisNoEncontradoException.class)
	public ResponseEntity<ProblemDetail> analisisNoEncontrado(AnalisisNoEncontradoException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Análisis no encontrado");
		problem.setTitle("No encontrado");
		problem.setProperty("code", "analisis_no_encontrado");
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.header("Content-Type", "application/problem+json;charset=UTF-8")
				.body(problem);
	}

	@ExceptionHandler(ServicioNoDisponibleException.class)
	public ResponseEntity<ProblemDetail> notificacionesNoDisponible(ServicioNoDisponibleException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.SERVICE_UNAVAILABLE,
				"El servicio de notificaciones no está disponible. La solicitud se conservó; puedes reintentar.");
		problem.setTitle("Servicio no disponible");
		problem.setProperty("code", ServicioNoDisponibleException.CODIGO);
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
				.header("Content-Type", "application/problem+json;charset=UTF-8")
				.body(problem);
	}

	@ExceptionHandler(TimeoutNotificacionException.class)
	public ResponseEntity<ProblemDetail> notificacionesTimeout(TimeoutNotificacionException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.GATEWAY_TIMEOUT,
				"El servicio de notificaciones no respondió a tiempo (máx. 5 s). La solicitud se conservó; puedes reintentar.");
		problem.setTitle("Tiempo de espera agotado");
		problem.setProperty("code", TimeoutNotificacionException.CODIGO);
		return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
				.header("Content-Type", "application/problem+json;charset=UTF-8")
				.body(problem);
	}

	@ExceptionHandler(RespuestaInvalidaException.class)
	public ResponseEntity<ProblemDetail> notificacionesRespuestaInvalida(RespuestaInvalidaException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_GATEWAY,
				"El servicio de notificaciones respondió con un formato inesperado. La solicitud se conservó; puedes reintentar.");
		problem.setTitle("Respuesta inválida");
		problem.setProperty("code", RespuestaInvalidaException.CODIGO);
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
				.header("Content-Type", "application/problem+json;charset=UTF-8")
				.body(problem);
	}

	@ExceptionHandler(SolicitudNoEncontradaException.class)
	public ResponseEntity<ProblemDetail> solicitudNoEncontrada(SolicitudNoEncontradaException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Solicitud no encontrada");
		problem.setTitle("No encontrada");
		problem.setProperty("code", "solicitud_no_encontrada");
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.header("Content-Type", "application/problem+json;charset=UTF-8")
				.body(problem);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ProblemDetail> errorInterno(Exception ex) {
		String errorId = UUID.randomUUID().toString();
		log.error("error_interno errorId={}", errorId, ex);
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"Ocurrió un error interno. Identificador: " + errorId);
		problem.setTitle("Error interno");
		problem.setProperty("code", "error_interno");
		problem.setProperty("errorId", errorId);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.header("Content-Type", "application/problem+json;charset=UTF-8")
				.body(problem);
	}

	private static ResponseEntity<ProblemDetail> respuestaValidacion(List<CampoError> errores) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validación fallida");
		problem.setTitle("Validación fallida");
		problem.setProperty("code", "validacion_fallida");
		problem.setProperty("errores", errores.stream()
				.map(e -> Map.of("campo", e.campo(), "mensaje", e.mensaje()))
				.toList());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.header("Content-Type", "application/problem+json;charset=UTF-8")
				.body(problem);
	}

	private static CampoError aCampoError(FieldError error) {
		String mensaje = error.getDefaultMessage() != null ? error.getDefaultMessage() : "Valor inválido";
		return new CampoError(error.getField(), mensaje);
	}

	private static ValidacionSolicitudException buscarValidacionSolicitud(Throwable ex) {
		Throwable actual = ex;
		while (actual != null) {
			if (actual instanceof ValidacionSolicitudException validacion) {
				return validacion;
			}
			actual = actual.getCause();
		}
		return null;
	}

}