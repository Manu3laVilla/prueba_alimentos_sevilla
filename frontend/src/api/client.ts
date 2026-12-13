import type { ProblemDetailBody } from '../types'

export class ApiError extends Error {
  readonly status: number
  readonly code: string
  readonly detail: string
  readonly errores?: { campo: string; mensaje: string }[]

  constructor(
    status: number,
    code: string,
    detail: string,
    errores?: { campo: string; mensaje: string }[],
  ) {
    super(detail)
    this.name = 'ApiError'
    this.status = status
    this.code = code
    this.detail = detail
    this.errores = errores
  }
}

type FetchOptions = RequestInit & {
  timeoutMs?: number
  omitirRedireccion401?: boolean
}

let alNoAutenticado: (() => void) | null = null

export function registrarCallbackNoAutenticado(callback: () => void): void {
  alNoAutenticado = callback
}

const TIMEOUT_PREDETERMINADO_MS = 10_000

export async function apiFetch<T>(
  ruta: string,
  opciones: FetchOptions = {},
): Promise<T> {
  const { timeoutMs = TIMEOUT_PREDETERMINADO_MS, omitirRedireccion401, ...init } =
    opciones

  const controlador = new AbortController()
  const temporizador = window.setTimeout(
    () => controlador.abort(),
    timeoutMs,
  )

  const cabeceras = new Headers(init.headers)
  if (init.body != null && !cabeceras.has('Content-Type')) {
    cabeceras.set('Content-Type', 'application/json')
  }

  try {
    const respuesta = await fetch(ruta, {
      ...init,
      credentials: 'same-origin',
      signal: controlador.signal,
      headers: cabeceras,
    })

    if (!respuesta.ok) {
      let cuerpo: ProblemDetailBody = {}
      const texto = await respuesta.text()
      if (texto) {
        try {
          cuerpo = JSON.parse(texto) as ProblemDetailBody
        } catch {
          cuerpo = { detail: texto }
        }
      }

      if (
        respuesta.status === 401 &&
        !omitirRedireccion401 &&
        alNoAutenticado
      ) {
        alNoAutenticado()
      }

      throw new ApiError(
        respuesta.status,
        cuerpo.code ?? 'error_desconocido',
        cuerpo.detail ?? 'La solicitud no se pudo completar',
        cuerpo.errores,
      )
    }

    if (respuesta.status === 204) {
      return undefined as T
    }

    const tipo = respuesta.headers.get('Content-Type') ?? ''
    if (!tipo.includes('application/json')) {
      return undefined as T
    }

    return (await respuesta.json()) as T
  } catch (error) {
    if (error instanceof ApiError) {
      throw error
    }
    if (error instanceof DOMException && error.name === 'AbortError') {
      throw new ApiError(
        408,
        'tiempo_agotado',
        'La operación tardó demasiado. Comprueba la conexión e inténtalo de nuevo.',
      )
    }
    throw new ApiError(
      0,
      'red_no_disponible',
      'No se pudo conectar con el servidor',
    )
  } finally {
    window.clearTimeout(temporizador)
  }
}