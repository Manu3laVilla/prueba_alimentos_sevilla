import type { Estado, Prioridad } from '../types'

type BadgeTipo = 'estado' | 'prioridad'

const CLASE_ESTADO: Record<Estado, string> = {
  Pendiente: 'badge--estado-pendiente',
  'En curso': 'badge--estado-en-curso',
  Resuelta: 'badge--estado-resuelta',
}

const CLASE_PRIORIDAD: Record<Prioridad, string> = {
  Baja: 'badge--prioridad-baja',
  Media: 'badge--prioridad-media',
  Alta: 'badge--prioridad-alta',
}

export function BadgeEstado({ valor }: { valor: Estado }) {
  return <span className={`badge ${CLASE_ESTADO[valor]}`}>{valor}</span>
}

export function BadgePrioridad({ valor }: { valor: Prioridad }) {
  return <span className={`badge ${CLASE_PRIORIDAD[valor]}`}>{valor}</span>
}

export function Badge({
  tipo,
  valor,
}: {
  tipo: BadgeTipo
  valor: Estado | Prioridad
}) {
  if (tipo === 'estado') {
    return <BadgeEstado valor={valor as Estado} />
  }
  return <BadgePrioridad valor={valor as Prioridad} />
}