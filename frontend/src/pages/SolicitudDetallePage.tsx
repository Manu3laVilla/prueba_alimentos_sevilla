import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { eliminarSolicitud, obtenerSolicitud } from '../api/solicitudes'
import { ApiError } from '../api/client'
import { AppLayout } from '../components/AppLayout'
import { BadgeEstado, BadgePrioridad } from '../components/Badge'
import { ConfirmDialog } from '../components/ConfirmDialog'
import { EnviarNotificacion } from '../components/EnviarNotificacion'
import { ErrorState } from '../components/ErrorState'
import { Loading } from '../components/Loading'
import { TarjetaAnalisis } from '../components/TarjetaAnalisis'
import type { SolicitudDetalle } from '../types'
import { formatearFechaEsCo } from '../utils/fecha'

export function SolicitudDetallePage() {
  const navigate = useNavigate()
  const { id } = useParams()
  const solicitudId = Number(id)
  const [detalle, setDetalle] = useState<SolicitudDetalle | null>(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [dialogoEliminarAbierto, setDialogoEliminarAbierto] = useState(false)
  const [eliminando, setEliminando] = useState(false)

  const cargar = useCallback(async () => {
    if (!Number.isFinite(solicitudId)) {
      setError('Identificador de solicitud no válido')
      setCargando(false)
      return
    }
    setCargando(true)
    setError(null)
    try {
      const data = await obtenerSolicitud(solicitudId)
      setDetalle(data)
    } catch (err) {
      setDetalle(null)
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

  async function confirmarEliminar() {
    if (!detalle) {
      return
    }
    setEliminando(true)
    try {
      await eliminarSolicitud(detalle.id)
      navigate('/solicitudes', {
        replace: true,
        state: {
          aviso: `Se eliminó la solicitud ${detalle.codigo} correctamente.`,
        },
      })
    } catch (err) {
      setEliminando(false)
      setDialogoEliminarAbierto(false)
      setError(
        err instanceof ApiError ? err.detail : 'No se pudo eliminar la solicitud',
      )
    }
  }

  return (
    <AppLayout>
      <div className="pagina-detalle">
        <Link to="/solicitudes" className="enlace-volver">
          ← Volver al listado
        </Link>

        {cargando ? <Loading texto="Cargando detalle…" /> : null}

        {!cargando && error ? (
          <ErrorState mensaje={error} onReintentar={() => void cargar()} />
        ) : null}

        {!cargando && !error && detalle ? (
          <>
            <article className="detalle-solicitud">
              <header className="detalle-solicitud__cabecera">
                <div>
                  <p className="detalle-solicitud__codigo">{detalle.codigo}</p>
                  <h1 className="detalle-solicitud__titulo">{detalle.titulo}</h1>
                </div>
                <div className="detalle-solicitud__badges">
                  <BadgeEstado valor={detalle.estado} />
                  <BadgePrioridad valor={detalle.prioridad} />
                </div>
              </header>

              <dl className="detalle-solicitud__datos detalle-solicitud__datos--completo">
                <div>
                  <dt>Área</dt>
                  <dd>{detalle.area}</dd>
                </div>
                <div>
                  <dt>Estado</dt>
                  <dd>{detalle.estado}</dd>
                </div>
                <div>
                  <dt>Prioridad</dt>
                  <dd>{detalle.prioridad}</dd>
                </div>
                <div>
                  <dt>Creador</dt>
                  <dd>{detalle.creador.nombre}</dd>
                </div>
                <div>
                  <dt>Creada</dt>
                  <dd>{formatearFechaEsCo(detalle.creadoEn)}</dd>
                </div>
                <div>
                  <dt>Actualizada</dt>
                  <dd>{formatearFechaEsCo(detalle.actualizadoEn)}</dd>
                </div>
              </dl>

              <section className="detalle-solicitud__descripcion">
                <h2>Descripción</h2>
                <p className="detalle-solicitud__descripcion-texto">
                  {detalle.descripcion}
                </p>
              </section>

              <div className="detalle-solicitud__acciones">
                <Link
                  to={`/solicitudes/${detalle.id}/editar`}
                  className="boton boton--secundario"
                >
                  Editar
                </Link>
                <button
                  type="button"
                  className="boton boton--peligro"
                  onClick={() => setDialogoEliminarAbierto(true)}
                >
                  Eliminar
                </button>
              </div>
            </article>

            <TarjetaAnalisis detalle={detalle} onActualizado={cargar} />
            <EnviarNotificacion solicitudId={detalle.id} />
          </>
        ) : null}

        <ConfirmDialog
          abierto={dialogoEliminarAbierto}
          titulo="Eliminar solicitud"
          mensaje={
            detalle
              ? `¿Eliminar «${detalle.titulo}» (${detalle.codigo})? Esta acción no se puede deshacer.`
              : ''
          }
          textoConfirmar="Eliminar"
          enviando={eliminando}
          onCancelar={() => setDialogoEliminarAbierto(false)}
          onConfirmar={() => void confirmarEliminar()}
        />
      </div>
    </AppLayout>
  )
}