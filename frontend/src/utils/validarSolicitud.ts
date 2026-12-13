import type { Area, Estado, Prioridad } from '../types'

export interface ValoresFormularioSolicitud {
  titulo: string
  descripcion: string
  area: Area | ''
  estado: Estado | ''
  prioridad: Prioridad | ''
}

export type ModoFormularioSolicitud = 'crear' | 'editar'

export function validarSolicitudCliente(
  valores: ValoresFormularioSolicitud,
  modo: ModoFormularioSolicitud,
): Record<string, string> {
  const errores: Record<string, string> = {}
  const titulo = valores.titulo.trim()
  const descripcion = valores.descripcion.trim()

  if (!titulo) {
    errores.titulo = 'El título es obligatorio'
  } else if (titulo.length < 5 || titulo.length > 120) {
    errores.titulo = 'El título debe tener entre 5 y 120 caracteres'
  }

  if (!descripcion) {
    errores.descripcion = 'La descripción es obligatoria'
  } else if (descripcion.length < 10 || descripcion.length > 2000) {
    errores.descripcion = 'La descripción debe tener entre 10 y 2000 caracteres'
  }

  if (!valores.area) {
    errores.area = 'El área es obligatoria'
  }

  if (!valores.prioridad) {
    errores.prioridad = 'La prioridad es obligatoria'
  }

  if (modo === 'editar' && !valores.estado) {
    errores.estado = 'El estado es obligatorio'
  }

  return errores
}