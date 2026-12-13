import type { Area, Estado, Prioridad, SolicitudCuerpo } from '../types'
import type { ValoresFormularioSolicitud } from './validarSolicitud'

export function cuerpoCreacionDesdeFormulario(
  valores: ValoresFormularioSolicitud,
): SolicitudCuerpo {
  return {
    titulo: valores.titulo,
    descripcion: valores.descripcion,
    area: valores.area as Area,
    prioridad: valores.prioridad as Prioridad,
  }
}

export function cuerpoEdicionDesdeFormulario(
  valores: ValoresFormularioSolicitud,
): SolicitudCuerpo & { estado: Estado } {
  return {
    titulo: valores.titulo,
    descripcion: valores.descripcion,
    area: valores.area as Area,
    prioridad: valores.prioridad as Prioridad,
    estado: valores.estado as Estado,
  }
}