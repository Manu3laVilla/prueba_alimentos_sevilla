import type {
  CatalogosResponse,
  FiltrosSolicitudes,
  ResumenIndicadores,
  SolicitudCuerpo,
  SolicitudDetalle,
  SolicitudResumen,
} from '../types'
import { apiFetch } from './client'

function parametrosConsulta(filtros: FiltrosSolicitudes): string {
  const params = new URLSearchParams()
  if (filtros.estado) params.set('estado', filtros.estado)
  if (filtros.prioridad) params.set('prioridad', filtros.prioridad)
  if (filtros.area) params.set('area', filtros.area)
  const cadena = params.toString()
  return cadena ? `?${cadena}` : ''
}

export function listarSolicitudes(
  filtros: FiltrosSolicitudes = {},
): Promise<SolicitudResumen[]> {
  return apiFetch<SolicitudResumen[]>(
    `/api/solicitudes${parametrosConsulta(filtros)}`,
  )
}

export function obtenerResumenSolicitudes(): Promise<ResumenIndicadores> {
  return apiFetch<ResumenIndicadores>('/api/solicitudes/resumen')
}

export function obtenerSolicitud(id: number): Promise<SolicitudDetalle> {
  return apiFetch<SolicitudDetalle>(`/api/solicitudes/${id}`)
}

export function obtenerCatalogos(): Promise<CatalogosResponse> {
  return apiFetch<CatalogosResponse>('/api/catalogos')
}

export function crearSolicitud(
  cuerpo: SolicitudCuerpo,
): Promise<SolicitudResumen> {
  return apiFetch<SolicitudResumen>('/api/solicitudes', {
    method: 'POST',
    body: JSON.stringify(cuerpo),
  })
}

export function actualizarSolicitud(
  id: number,
  cuerpo: SolicitudCuerpo & { estado: NonNullable<SolicitudCuerpo['estado']> },
): Promise<SolicitudResumen> {
  return apiFetch<SolicitudResumen>(`/api/solicitudes/${id}`, {
    method: 'PUT',
    body: JSON.stringify(cuerpo),
  })
}

export function eliminarSolicitud(id: number): Promise<void> {
  return apiFetch<void>(`/api/solicitudes/${id}`, {
    method: 'DELETE',
  })
}