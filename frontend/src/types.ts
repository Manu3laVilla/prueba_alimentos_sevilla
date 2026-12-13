export type Area = 'Tecnología' | 'Finanzas' | 'Recursos Humanos' | 'Operaciones'

export type Estado = 'Pendiente' | 'En curso' | 'Resuelta'

export type Prioridad = 'Baja' | 'Media' | 'Alta'

export interface UsuarioSesion {
  id: number
  nombre: string
  email: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface SolicitudResumen {
  id: number
  codigo: string
  titulo: string
  area: Area
  estado: Estado
  prioridad: Prioridad
  creadoEn: string
  actualizadoEn: string
}

export interface SolicitudCuerpo {
  titulo: string
  descripcion: string
  area: Area
  prioridad: Prioridad
  estado?: Estado
}

export interface CreadorResumen {
  id: number
  nombre: string
}

export interface AnalisisResponse {
  categoria: string
  area: Area
  prioridad: Prioridad
  impacto: string
  accion_recomendada: string
  origen: string
  version_analizador: string
  creadoEn: string
}

export type UltimoAnalisisResumen = AnalisisResponse

export interface SolicitudDetalle {
  id: number
  codigo: string
  titulo: string
  descripcion: string
  area: Area
  estado: Estado
  prioridad: Prioridad
  creador: CreadorResumen
  creadoEn: string
  actualizadoEn: string
  ultimoAnalisis: UltimoAnalisisResumen | null
}

export interface ResumenIndicadores {
  total: number
  pendientes: number
}

export interface CatalogosResponse {
  areas: string[]
  estados: string[]
  prioridades: string[]
}

export interface CampoError {
  campo: string
  mensaje: string
}

export interface ProblemDetailBody {
  title?: string
  status?: number
  detail?: string
  code?: string
  errores?: CampoError[]
}

export interface FiltrosSolicitudes {
  estado?: Estado
  prioridad?: Prioridad
  area?: Area
}

export interface EnvioNotificacionResponse {
  notificacionId: string
  estado: string
  enviadoEn: string
}

export interface EnvioNotificacionIntento {
  resultado: 'RECIBIDA' | 'FALLIDA'
  notificacionId: string | null
  codigoError: string | null
  creadoEn: string
}