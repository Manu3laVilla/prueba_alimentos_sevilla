import { useMemo, useState, type FormEvent } from 'react'
import { ApiError } from '../api/client'
import type { CatalogosResponse, SolicitudDetalle } from '../types'
import {
  validarSolicitudCliente,
  type ModoFormularioSolicitud,
  type ValoresFormularioSolicitud,
} from '../utils/validarSolicitud'

interface SolicitudFormProps {
  modo: ModoFormularioSolicitud
  catalogos: CatalogosResponse
  valoresIniciales?: Partial<ValoresFormularioSolicitud>
  tituloPagina: string
  onEnviar: (valores: ValoresFormularioSolicitud) => Promise<void>
  onCancelar: () => void
}

const VACIO: ValoresFormularioSolicitud = {
  titulo: '',
  descripcion: '',
  area: '',
  estado: '',
  prioridad: '',
}

export function valoresDesdeDetalle(
  detalle: SolicitudDetalle,
): ValoresFormularioSolicitud {
  return {
    titulo: detalle.titulo,
    descripcion: detalle.descripcion,
    area: detalle.area,
    estado: detalle.estado,
    prioridad: detalle.prioridad,
  }
}

export function SolicitudForm({
  modo,
  catalogos,
  valoresIniciales,
  tituloPagina,
  onEnviar,
  onCancelar,
}: SolicitudFormProps) {
  const [valores, setValores] = useState<ValoresFormularioSolicitud>({
    ...VACIO,
    ...valoresIniciales,
  })
  const [erroresCliente, setErroresCliente] = useState<Record<string, string>>({})
  const [erroresServidor, setErroresServidor] = useState<Record<string, string>>({})
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  const erroresCampo = useMemo(
    () => ({ ...erroresCliente, ...erroresServidor }),
    [erroresCliente, erroresServidor],
  )

  const tituloLargo = valores.titulo.trim().length
  const descripcionLarga = valores.descripcion.trim().length

  function actualizarCampo<K extends keyof ValoresFormularioSolicitud>(
    campo: K,
    valor: ValoresFormularioSolicitud[K],
  ) {
    setValores((previos) => ({ ...previos, [campo]: valor }))
    setErroresCliente((previos) => {
      if (!previos[campo]) {
        return previos
      }
      const siguientes = { ...previos }
      delete siguientes[campo]
      return siguientes
    })
    setErroresServidor((previos) => {
      if (!previos[campo]) {
        return previos
      }
      const siguientes = { ...previos }
      delete siguientes[campo]
      return siguientes
    })
  }

  async function manejarEnvio(evento: FormEvent) {
    evento.preventDefault()
    setErrorGeneral(null)
    setErroresServidor({})

    const errores = validarSolicitudCliente(valores, modo)
    setErroresCliente(errores)
    if (Object.keys(errores).length > 0) {
      return
    }

    setEnviando(true)
    try {
      await onEnviar({
        ...valores,
        titulo: valores.titulo.trim(),
        descripcion: valores.descripcion.trim(),
      })
    } catch (error) {
      if (error instanceof ApiError) {
        if (error.errores?.length) {
          const porCampo: Record<string, string> = {}
          for (const item of error.errores) {
            porCampo[item.campo] = item.mensaje
          }
          setErroresServidor(porCampo)
        }
        setErrorGeneral(error.detail)
      } else {
        setErrorGeneral('No se pudo guardar la solicitud')
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section className="formulario-solicitud">
      <h1 className="pagina-solicitudes__titulo">{tituloPagina}</h1>
      <form className="formulario" onSubmit={(evento) => void manejarEnvio(evento)}>
        <label className="campo">
          <span className="campo__etiqueta">Título</span>
          <input
            type="text"
            name="titulo"
            value={valores.titulo}
            maxLength={120}
            disabled={enviando}
            aria-invalid={Boolean(erroresCampo.titulo)}
            aria-describedby="contador-titulo"
            onChange={(evento) => actualizarCampo('titulo', evento.target.value)}
          />
          <span id="contador-titulo" className="campo__contador">
            {tituloLargo}/120
          </span>
          {erroresCampo.titulo ? (
            <span className="campo__error" role="alert">
              {erroresCampo.titulo}
            </span>
          ) : null}
        </label>

        <label className="campo">
          <span className="campo__etiqueta">Descripción</span>
          <textarea
            name="descripcion"
            rows={6}
            value={valores.descripcion}
            maxLength={2000}
            disabled={enviando}
            aria-invalid={Boolean(erroresCampo.descripcion)}
            aria-describedby="contador-descripcion"
            onChange={(evento) => actualizarCampo('descripcion', evento.target.value)}
          />
          <span id="contador-descripcion" className="campo__contador">
            {descripcionLarga}/2000
          </span>
          {erroresCampo.descripcion ? (
            <span className="campo__error" role="alert">
              {erroresCampo.descripcion}
            </span>
          ) : null}
        </label>

        <label className="campo">
          <span className="campo__etiqueta">Área</span>
          <select
            value={valores.area}
            disabled={enviando}
            aria-invalid={Boolean(erroresCampo.area)}
            onChange={(evento) =>
              actualizarCampo('area', evento.target.value as ValoresFormularioSolicitud['area'])
            }
          >
            <option value="">Selecciona un área</option>
            {catalogos.areas.map((area) => (
              <option key={area} value={area}>
                {area}
              </option>
            ))}
          </select>
          {erroresCampo.area ? (
            <span className="campo__error" role="alert">
              {erroresCampo.area}
            </span>
          ) : null}
        </label>

        <label className="campo">
          <span className="campo__etiqueta">Prioridad</span>
          <select
            value={valores.prioridad}
            disabled={enviando}
            aria-invalid={Boolean(erroresCampo.prioridad)}
            onChange={(evento) =>
              actualizarCampo(
                'prioridad',
                evento.target.value as ValoresFormularioSolicitud['prioridad'],
              )
            }
          >
            <option value="">Selecciona una prioridad</option>
            {catalogos.prioridades.map((prioridad) => (
              <option key={prioridad} value={prioridad}>
                {prioridad}
              </option>
            ))}
          </select>
          {erroresCampo.prioridad ? (
            <span className="campo__error" role="alert">
              {erroresCampo.prioridad}
            </span>
          ) : null}
        </label>

        {modo === 'editar' ? (
          <label className="campo">
            <span className="campo__etiqueta">Estado</span>
            <select
              value={valores.estado}
              disabled={enviando}
              aria-invalid={Boolean(erroresCampo.estado)}
              onChange={(evento) =>
                actualizarCampo(
                  'estado',
                  evento.target.value as ValoresFormularioSolicitud['estado'],
                )
              }
            >
              <option value="">Selecciona un estado</option>
              {catalogos.estados.map((estado) => (
                <option key={estado} value={estado}>
                  {estado}
                </option>
              ))}
            </select>
            {erroresCampo.estado ? (
              <span className="campo__error" role="alert">
                {erroresCampo.estado}
              </span>
            ) : null}
          </label>
        ) : null}

        {errorGeneral ? (
          <p className="mensaje-error" role="alert">
            {errorGeneral}
          </p>
        ) : null}

        <div className="formulario__acciones">
          <button
            type="button"
            className="boton boton--secundario"
            onClick={onCancelar}
            disabled={enviando}
          >
            Cancelar
          </button>
          <button type="submit" className="boton boton--primario" disabled={enviando}>
            {enviando ? 'Guardando…' : 'Guardar'}
          </button>
        </div>
      </form>
    </section>
  )
}