import { useMemo, useState } from 'react'
import { generarAnalisis } from '../api/analisis'
import { actualizarSolicitud } from '../api/solicitudes'
import { ApiError } from '../api/client'
import type { SolicitudDetalle } from '../types'
import { cuerpoEdicionDesdeFormulario } from '../utils/solicitudCuerpo'
import type { ValoresFormularioSolicitud } from '../utils/validarSolicitud'
import { formatearFechaEsCo } from '../utils/fecha'
import { ConfirmDialog } from './ConfirmDialog'

interface TarjetaAnalisisProps {
  detalle: SolicitudDetalle
  onActualizado: () => Promise<void>
}

export function TarjetaAnalisis({ detalle, onActualizado }: TarjetaAnalisisProps) {
  const analisis = detalle.ultimoAnalisis
  const [generando, setGenerando] = useState(false)
  const [aplicando, setAplicando] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [dialogoAplicarAbierto, setDialogoAplicarAbierto] = useState(false)

  const difiereSugerencia = useMemo(() => {
    if (!analisis) {
      return false
    }
    return (
      analisis.area !== detalle.area || analisis.prioridad !== detalle.prioridad
    )
  }, [analisis, detalle.area, detalle.prioridad])

  async function manejarGenerar() {
    setGenerando(true)
    setError(null)
    try {
      await generarAnalisis(detalle.id)
      await onActualizado()
    } catch (err) {
      setError(
        err instanceof ApiError ? err.detail : 'No se pudo generar el análisis',
      )
    } finally {
      setGenerando(false)
    }
  }

  async function confirmarAplicarSugerencia() {
    if (!analisis) {
      return
    }
    setAplicando(true)
    setError(null)
    const valores: ValoresFormularioSolicitud = {
      titulo: detalle.titulo,
      descripcion: detalle.descripcion,
      area: analisis.area,
      prioridad: analisis.prioridad,
      estado: detalle.estado,
    }
    try {
      await actualizarSolicitud(detalle.id, cuerpoEdicionDesdeFormulario(valores))
      setDialogoAplicarAbierto(false)
      await onActualizado()
    } catch (err) {
      setError(
        err instanceof ApiError ? err.detail : 'No se pudo aplicar la sugerencia',
      )
    } finally {
      setAplicando(false)
    }
  }

  if (!analisis) {
    return (
      <section className="tarjeta-analisis" aria-label="Análisis de IA">
        <h2 className="tarjeta-analisis__titulo">Análisis de IA</h2>
        <p className="tarjeta-analisis__mensaje-vacio">Análisis no disponible</p>
        {error ? (
          <p className="mensaje-error" role="alert">
            {error}
          </p>
        ) : null}
        <button
          type="button"
          className="boton boton--secundario"
          onClick={() => void manejarGenerar()}
          disabled={generando}
        >
          {generando ? 'Generando…' : 'Generar análisis'}
        </button>
      </section>
    )
  }

  return (
    <section className="tarjeta-analisis" aria-label="Análisis de IA">
      <header className="tarjeta-analisis__cabecera">
        <h2 className="tarjeta-analisis__titulo">Análisis de IA</h2>
        <span className="tarjeta-analisis__badge">
          Análisis simulado (reglas locales) · Sugerencia
        </span>
      </header>

      <dl className="tarjeta-analisis__campos">
        <Campo etiqueta="Categoría" valor={analisis.categoria} />
        <Campo etiqueta="Área sugerida" valor={analisis.area} />
        <Campo etiqueta="Prioridad sugerida" valor={analisis.prioridad} />
        <Campo etiqueta="Impacto" valor={analisis.impacto} />
        <Campo etiqueta="Acción recomendada" valor={analisis.accion_recomendada} />
      </dl>

      <p className="tarjeta-analisis__fecha">
        Generado el {formatearFechaEsCo(analisis.creadoEn)}
      </p>

      {error ? (
        <p className="mensaje-error" role="alert">
          {error}
        </p>
      ) : null}

      {difiereSugerencia ? (
        <button
          type="button"
          className="boton boton--primario"
          onClick={() => setDialogoAplicarAbierto(true)}
        >
          Aplicar sugerencia
        </button>
      ) : null}

      <ConfirmDialog
        abierto={dialogoAplicarAbierto}
        titulo="Aplicar sugerencia"
        mensaje={
          analisis
            ? `¿Aplicar la sugerencia del análisis simulado? Área: ${detalle.area} → ${analisis.area} · Prioridad: ${detalle.prioridad} → ${analisis.prioridad}. El título, la descripción y el estado no cambian.`
            : ''
        }
        textoConfirmar="Confirmar"
        enviando={aplicando}
        onCancelar={() => setDialogoAplicarAbierto(false)}
        onConfirmar={() => void confirmarAplicarSugerencia()}
      />
    </section>
  )
}

function Campo({ etiqueta, valor }: { etiqueta: string; valor: string }) {
  return (
    <div>
      <dt>{etiqueta}</dt>
      <dd>{valor}</dd>
    </div>
  )
}