import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { crearSolicitud, obtenerCatalogos } from '../api/solicitudes'
import { ApiError } from '../api/client'
import { AppLayout } from '../components/AppLayout'
import { ErrorState } from '../components/ErrorState'
import { Loading } from '../components/Loading'
import { SolicitudForm } from '../components/SolicitudForm'
import type { CatalogosResponse } from '../types'
import { cuerpoCreacionDesdeFormulario } from '../utils/solicitudCuerpo'
import type { ValoresFormularioSolicitud } from '../utils/validarSolicitud'

export function NuevaSolicitudPage() {
  const navigate = useNavigate()
  const [catalogos, setCatalogos] = useState<CatalogosResponse | null>(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let activo = true
    obtenerCatalogos()
      .then((data) => {
        if (activo) setCatalogos(data)
      })
      .catch((err) => {
        if (!activo) return
        setError(
          err instanceof ApiError ? err.detail : 'No se pudieron cargar los catálogos',
        )
      })
      .finally(() => {
        if (activo) setCargando(false)
      })
    return () => {
      activo = false
    }
  }, [])

  async function guardar(valores: ValoresFormularioSolicitud) {
    const creada = await crearSolicitud(cuerpoCreacionDesdeFormulario(valores))
    navigate(`/solicitudes/${creada.id}`)
  }

  return (
    <AppLayout>
      <div className="pagina-formulario">
        {cargando ? <Loading texto="Preparando formulario…" /> : null}
        {!cargando && error ? (
          <ErrorState
            mensaje={error}
            onReintentar={() => window.location.reload()}
          />
        ) : null}
        {!cargando && catalogos ? (
          <SolicitudForm
            modo="crear"
            catalogos={catalogos}
            tituloPagina="Nueva solicitud"
            onEnviar={guardar}
            onCancelar={() => navigate('/solicitudes')}
          />
        ) : null}
      </div>
    </AppLayout>
  )
}