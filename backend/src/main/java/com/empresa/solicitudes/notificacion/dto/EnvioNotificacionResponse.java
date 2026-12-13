package com.empresa.solicitudes.notificacion.dto;

import java.time.Instant;

public record EnvioNotificacionResponse(String notificacionId, String estado, Instant enviadoEn) {
}