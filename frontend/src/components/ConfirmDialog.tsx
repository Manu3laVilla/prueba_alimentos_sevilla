import { useEffect, useId, useRef } from 'react'

interface ConfirmDialogProps {
  abierto: boolean
  titulo: string
  mensaje: string
  textoConfirmar: string
  enviando?: boolean
  onConfirmar: () => void
  onCancelar: () => void
}

export function ConfirmDialog({
  abierto,
  titulo,
  mensaje,
  textoConfirmar,
  enviando = false,
  onConfirmar,
  onCancelar,
}: ConfirmDialogProps) {
  const tituloId = useId()
  const mensajeId = useId()
  const botonCancelarRef = useRef<HTMLButtonElement>(null)

  useEffect(() => {
    if (!abierto) {
      return
    }
    botonCancelarRef.current?.focus()
  }, [abierto])

  useEffect(() => {
    if (!abierto) {
      return
    }
    const manejarTecla = (evento: KeyboardEvent) => {
      if (evento.key === 'Escape') {
        onCancelar()
      }
    }
    window.addEventListener('keydown', manejarTecla)
    return () => window.removeEventListener('keydown', manejarTecla)
  }, [abierto, onCancelar])

  if (!abierto) {
    return null
  }

  return (
    <div className="dialogo__fondo" onClick={onCancelar}>
      <div
        className="dialogo"
        role="dialog"
        aria-modal="true"
        aria-labelledby={tituloId}
        aria-describedby={mensajeId}
        onClick={(evento) => evento.stopPropagation()}
      >
        <h2 id={tituloId} className="dialogo__titulo">
          {titulo}
        </h2>
        <p id={mensajeId} className="dialogo__mensaje">
          {mensaje}
        </p>
        <div className="dialogo__acciones">
          <button
            ref={botonCancelarRef}
            type="button"
            className="boton boton--secundario"
            onClick={onCancelar}
            disabled={enviando}
          >
            Cancelar
          </button>
          <button
            type="button"
            className="boton boton--peligro"
            onClick={onConfirmar}
            disabled={enviando}
          >
            {enviando ? 'Procesando…' : textoConfirmar}
          </button>
        </div>
      </div>
    </div>
  )
}