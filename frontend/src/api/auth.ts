import type { LoginRequest, UsuarioSesion } from '../types'
import { apiFetch } from './client'

export function obtenerSesionActual(): Promise<UsuarioSesion> {
  return apiFetch<UsuarioSesion>('/api/auth/me', { omitirRedireccion401: true })
}

export function iniciarSesion(
  credenciales: LoginRequest,
): Promise<UsuarioSesion> {
  return apiFetch<UsuarioSesion>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(credenciales),
    omitirRedireccion401: true,
  })
}

export function cerrarSesion(): Promise<void> {
  return apiFetch<void>('/api/auth/logout', { method: 'POST' })
}