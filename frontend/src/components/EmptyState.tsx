import type { VarianteVacio } from './emptyTypes'

const MENSAJES: Record<VarianteVacio, string> = {
  'sin-solicitudes': 'Aún no hay solicitudes',
  'sin-resultados': 'Ningún resultado con estos filtros',
}

export function EmptyState({ variante }: { variante: VarianteVacio }) {
  return (
    <div className="estado-pantalla estado-pantalla--vacio" role="status">
      <p className="estado-pantalla__texto">{MENSAJES[variante]}</p>
    </div>
  )
}