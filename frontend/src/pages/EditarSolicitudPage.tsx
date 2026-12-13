import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import {
  actualizarSolicitud,
  obtenerCatalogos,
  obtenerSolicitud,
} from '../api/solicitudes'
import { ApiError } from '../api/client'
import { AppLayout } from '../components/AppLayout'
import { ErrorState } from '../components/ErrorState'
import { Loading } from '../components/Loading'
import { SolicitudForm, valoresDesdeDetalle } from '../components/SolicitudForm'
import type { CatalogosResponse, SolicitudDetalle } from '../types'
import { cuerpoEdicionDesdeFormulario } from '../utils/solicitudCuerpo'
import type { ValoresFormularioSolicitud } from '../utils/validarSolicitud'

export function EditarSolicitudPage() {
  const navigate = useNavigate()
  const { id } = useParams()
  const solicitudId = Number(id)
  const [catalogos, setCatalogos] = useState<CatalogosResponse | null>(null)
  const [detalle, setDetalle] = useState<SolicitudDetalle | null>(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(async () => {
    if (!Number.isFinite(solicitudId)) {
      setError('Identificador de solicitud no válido')
      setCargando(false)
      return
    }
    setCargando(true)
    setError(null)
    try {
      const [catalogosData, detalleData] = await Promise.all([
        obtenerCatalogos(),
        obtenerSolicitud(solicitudId),
      ])
      setCatalogos(catalogosData)
      setDetalle(detalleData)
    } catch (err) {
      setError(
        err instanceof ApiError ? err.detail : 'No se pudo cargar la solicitud',
      )
    } finally {
      setCargando(false)
    }
  }, [solicitudId])

  useEffect(() => {
    void cargar()
  }, [cargar])

  async function guardar(valores: ValoresFormularioSolicitud) {
    await actualizarSolicitud(solicitudId, cuerpoEdicionDesdeFormulario(valores))
    navigate(`/solicitudes/${solicitudId}`)
  }

  return (
    <AppLayout>
      <div className="pagina-formulario">
        <Link to={`/solicitudes/${solicitudId}`} className="enlace-volver">
          ← Volver al detalle
        </Link>
        {cargando ? <Loading texto="Cargando solicitud…" /> : null}
        {!cargando && error ? (
          <ErrorState mensaje={error} onReintentar={() => void cargar()} />
        ) : null}
        {!cargando && !error && catalogos && detalle ? (
          <SolicitudForm
            modo="editar"
            catalogos={catalogos}
            valoresIniciales={valoresDesdeDetalle(detalle)}
            tituloPagina={`Editar ${detalle.codigo}`}
            onEnviar={guardar}
            onCancelar={() => navigate(`/solicitudes/${solicitudId}`)}
          />
        ) : null}
      </div>
    </AppLayout>
  )
}