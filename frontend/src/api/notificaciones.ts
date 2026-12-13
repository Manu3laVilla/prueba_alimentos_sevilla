import type { EnvioNotificacionIntento, EnvioNotificacionResponse } from '../types'
import { apiFetch } from './client'

export function enviarNotificacion(
  solicitudId: number,
): Promise<EnvioNotificacionResponse> {
  return apiFetch<EnvioNotificacionResponse>(
    `/api/solicitudes/${solicitudId}/notificaciones`,
    { method: 'POST' },
  )
}

export function listarIntentosNotificacion(
  solicitudId: number,
): Promise<EnvioNotificacionIntento[]> {
  return apiFetch<EnvioNotificacionIntento[]>(
    `/api/solicitudes/${solicitudId}/notificaciones`,
  )
}