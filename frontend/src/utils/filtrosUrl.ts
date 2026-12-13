import type { Area, Estado, FiltrosSolicitudes, Prioridad } from '../types'

const AREAS: readonly Area[] = [
  'Tecnología',
  'Finanzas',
  'Recursos Humanos',
  'Operaciones',
]
const ESTADOS: readonly Estado[] = ['Pendiente', 'En curso', 'Resuelta']
const PRIORIDADES: readonly Prioridad[] = ['Baja', 'Media', 'Alta']

function esArea(valor: string): valor is Area {
  return (AREAS as readonly string[]).includes(valor)
}

function esEstado(valor: string): valor is Estado {
  return (ESTADOS as readonly string[]).includes(valor)
}

function esPrioridad(valor: string): valor is Prioridad {
  return (PRIORIDADES as readonly string[]).includes(valor)
}

export function filtrosDesdeSearchParams(
  params: URLSearchParams,
): FiltrosSolicitudes {
  const filtros: FiltrosSolicitudes = {}
  const estado = params.get('estado')
  const prioridad = params.get('prioridad')
  const area = params.get('area')
  if (estado && esEstado(estado)) filtros.estado = estado
  if (prioridad && esPrioridad(prioridad)) filtros.prioridad = prioridad
  if (area && esArea(area)) filtros.area = area
  return filtros
}

export function tieneFiltrosActivos(filtros: FiltrosSolicitudes): boolean {
  return Boolean(filtros.estado || filtros.prioridad || filtros.area)
}

export function searchParamsDesdeFiltros(
  filtros: FiltrosSolicitudes,
): URLSearchParams {
  const params = new URLSearchParams()
  if (filtros.estado) params.set('estado', filtros.estado)
  if (filtros.prioridad) params.set('prioridad', filtros.prioridad)
  if (filtros.area) params.set('area', filtros.area)
  return params
}