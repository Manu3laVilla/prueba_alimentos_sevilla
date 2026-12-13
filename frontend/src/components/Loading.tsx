export function Loading({ texto }: { texto: string }) {
  return (
    <div className="estado-pantalla" role="status" aria-live="polite">
      <p className="estado-pantalla__texto">{texto}</p>
    </div>
  )
}