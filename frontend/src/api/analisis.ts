import type { AnalisisResponse } from '../types'
import { apiFetch } from './client'

export function obtenerUltimoAnalisis(
  solicitudId: number,
): Promise<AnalisisResponse> {
  return apiFetch<AnalisisResponse>(`/api/solicitudes/${solicitudId}/analisis`)
}

export function generarAnalisis(
  solicitudId: number,
): Promise<AnalisisResponse> {
  return apiFetch<AnalisisResponse>(`/api/solicitudes/${solicitudId}/analisis`, {
    method: 'POST',
  })
}