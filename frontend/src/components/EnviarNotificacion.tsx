import { useCallback, useEffect, useState } from 'react'
import {
  enviarNotificacion,
  listarIntentosNotificacion,
} from '../api/notificaciones'
import { ApiError } from '../api/client'
import type { EnvioNotificacionIntento, EnvioNotificacionResponse } from '../types'
import { formatearFechaEsCo } from '../utils/fecha'

interface EnviarNotificacionProps {
  solicitudId: number
}

export function EnviarNotificacion({ solicitudId }: EnviarNotificacionProps) {
  const [enviando, setEnviando] = useState(false)
  const [exito, setExito] = useState<EnvioNotificacionResponse | null>(null)
  const [errorDetalle, setErrorDetalle] = useState<string | null>(null)
  const [intentos, setIntentos] = useState<EnvioNotificacionIntento[]>([])

  const cargarIntentos = useCallback(async () => {
    try {
      const lista = await listarIntentosNotificacion(solicitudId)
      setIntentos(lista)
    } catch {
      setIntentos([])
    }
  }, [solicitudId])

  useEffect(() => {
    void cargarIntentos()
  }, [cargarIntentos])

  async function manejarEnvio() {
    setEnviando(true)
    setErrorDetalle(null)
    setExito(null)
    try {
      const respuesta = await enviarNotificacion(solicitudId)
      setExito(respuesta)
      await cargarIntentos()
    } catch (err) {
      setExito(null)
      setErrorDetalle(
        err instanceof ApiError ? err.detail : 'No se pudo enviar la notificación',
      )
      await cargarIntentos()
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section className="tarjeta-notificacion" aria-label="Notificaciones">
      <h2 className="tarjeta-notificacion__titulo">Notificación externa</h2>
      <p className="tarjeta-notificacion__intro">
        Envía los datos actuales de la solicitud al servicio local de notificaciones.
      </p>

      <button
        type="button"
        className="boton boton--primario"
        onClick={() => void manejarEnvio()}
        disabled={enviando}
      >
        {enviando ? 'Enviando…' : 'Enviar notificación'}
      </button>

      {exito ? (
        <p className="alerta alerta--exito" role="status">
          Notificación {exito.notificacionId} recibida ·{' '}
          {formatearFechaEsCo(exito.enviadoEn)}
        </p>
      ) : null}

      {errorDetalle ? (
        <div className="alerta alerta--error" role="alert">
          <p>{errorDetalle}</p>
          <button
            type="button"
            className="boton boton--secundario"
            onClick={() => void manejarEnvio()}
            disabled={enviando}
          >
            Reintentar
          </button>
        </div>
      ) : null}

      {intentos.length > 0 ? (
        <div className="tarjeta-notificacion__historial">
          <h3>Últimos intentos</h3>
          <ul>
            {intentos.map((intento, indice) => (
              <li key={`${intento.creadoEn}-${indice}`}>
                <span className={`intentos__estado intentos__estado--${intento.resultado.toLowerCase()}`}>
                  {intento.resultado === 'RECIBIDA' ? 'Recibida' : 'Fallida'}
                </span>
                {' · '}
                {intento.notificacionId ? intento.notificacionId : intento.codigoError ?? 'sin detalle'}
                {' · '}
                {formatearFechaEsCo(intento.creadoEn)}
              </li>
            ))}
          </ul>
        </div>
      ) : null}
    </section>
  )
}