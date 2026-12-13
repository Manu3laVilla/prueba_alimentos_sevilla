import type { ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export function AppLayout({ children }: { children: ReactNode }) {
  const { usuario, cerrarSesion } = useAuth()

  return (
    <div className="app">
      <header className="cabecera">
        <div className="cabecera__marca">
          <Link to="/solicitudes" className="cabecera__titulo">
            Gestión de solicitudes
          </Link>
        </div>
        {usuario ? (
          <div className="cabecera__usuario">
            <span className="cabecera__nombre">{usuario.nombre}</span>
            <button
              type="button"
              className="boton boton--texto"
              onClick={() => void cerrarSesion()}
            >
              Cerrar sesión
            </button>
          </div>
        ) : null}
      </header>
      <main className="contenido-principal">{children}</main>
    </div>
  )
}