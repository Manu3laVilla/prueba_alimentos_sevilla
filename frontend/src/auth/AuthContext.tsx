import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import { useNavigate } from 'react-router-dom'
import {
  cerrarSesion as apiCerrarSesion,
  iniciarSesion,
  obtenerSesionActual,
} from '../api/auth'
import { registrarCallbackNoAutenticado, ApiError } from '../api/client'
import type { UsuarioSesion } from '../types'

interface AuthContextValue {
  usuario: UsuarioSesion | null
  cargandoSesion: boolean
  iniciarSesion: (email: string, password: string) => Promise<void>
  cerrarSesion: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const navigate = useNavigate()
  const [usuario, setUsuario] = useState<UsuarioSesion | null>(null)
  const [cargandoSesion, setCargandoSesion] = useState(true)

  useEffect(() => {
    registrarCallbackNoAutenticado(() => {
      setUsuario(null)
      navigate('/login', { replace: true })
    })
  }, [navigate])

  useEffect(() => {
    let activo = true
    obtenerSesionActual()
      .then((sesion) => {
        if (activo) setUsuario(sesion)
      })
      .catch(() => {
        if (activo) setUsuario(null)
      })
      .finally(() => {
        if (activo) setCargandoSesion(false)
      })
    return () => {
      activo = false
    }
  }, [])

  const login = useCallback(async (email: string, password: string) => {
    const sesion = await iniciarSesion({ email, password })
    setUsuario(sesion)
  }, [])

  const logout = useCallback(async () => {
    try {
      await apiCerrarSesion()
    } catch (error) {
      if (!(error instanceof ApiError)) {
        throw error
      }
    } finally {
      setUsuario(null)
      navigate('/login', { replace: true })
    }
  }, [navigate])

  const valor = useMemo(
    () => ({
      usuario,
      cargandoSesion,
      iniciarSesion: login,
      cerrarSesion: logout,
    }),
    [usuario, cargandoSesion, login, logout],
  )

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext)
  if (!ctx) {
    throw new Error('useAuth debe usarse dentro de AuthProvider')
  }
  return ctx
}