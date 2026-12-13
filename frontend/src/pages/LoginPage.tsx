import { useEffect, useState, type FormEvent } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { ApiError } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import { Loading } from '../components/Loading'

export function LoginPage() {
  const { usuario, cargandoSesion, iniciarSesion } = useAuth()
  const navigate = useNavigate()
  const ubicacion = useLocation()
  const [email, setEmail] = useState('demo@empresa.test')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    if (!cargandoSesion && usuario) {
      const destino =
        (ubicacion.state as { desde?: string } | null)?.desde ?? '/solicitudes'
      navigate(destino, { replace: true })
    }
  }, [usuario, cargandoSesion, navigate, ubicacion.state])

  async function manejarEnvio(evento: FormEvent) {
    evento.preventDefault()
    setError(null)
    setEnviando(true)
    try {
      await iniciarSesion(email.trim(), password)
      const destino =
        (ubicacion.state as { desde?: string } | null)?.desde ?? '/solicitudes'
      navigate(destino, { replace: true })
    } catch (err) {
      if (err instanceof ApiError && err.code === 'credenciales_invalidas') {
        setError('Correo o contraseña incorrectos')
      } else if (err instanceof ApiError) {
        setError(err.detail)
      } else {
        setError('No se pudo iniciar sesión. Inténtalo de nuevo.')
      }
    } finally {
      setEnviando(false)
    }
  }

  if (cargandoSesion) {
    return <Loading texto="Comprobando sesión…" />
  }

  return (
    <div className="login">
      <div className="login__tarjeta">
        <h1 className="login__titulo">Iniciar sesión</h1>
        <p className="login__subtitulo">
          Acceso interno con las credenciales de demostración del entorno local.
        </p>
        <form className="formulario" onSubmit={(e) => void manejarEnvio(e)}>
          <label className="campo">
            <span className="campo__etiqueta">Correo</span>
            <input
              type="email"
              name="email"
              autoComplete="username"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              disabled={enviando}
            />
          </label>
          <label className="campo">
            <span className="campo__etiqueta">Contraseña</span>
            <input
              type="password"
              name="password"
              autoComplete="current-password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              disabled={enviando}
            />
          </label>
          {error ? (
            <p className="mensaje-error" role="alert">
              {error}
            </p>
          ) : null}
          <button type="submit" className="boton boton--primario" disabled={enviando}>
            {enviando ? 'Entrando…' : 'Entrar'}
          </button>
        </form>
      </div>
    </div>
  )
}