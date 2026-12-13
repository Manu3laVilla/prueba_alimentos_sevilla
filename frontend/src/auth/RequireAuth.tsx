import type { ReactNode } from 'react'
import { Navigate, useLocation } from 'react-router-dom'
import { Loading } from '../components/Loading'
import { useAuth } from './AuthContext'

export function RequireAuth({ children }: { children: ReactNode }) {
  const { usuario, cargandoSesion } = useAuth()
  const ubicacion = useLocation()

  if (cargandoSesion) {
    return <Loading texto="Comprobando sesión…" />
  }

  if (!usuario) {
    return <Navigate to="/login" replace state={{ desde: ubicacion.pathname }} />
  }

  return children
}