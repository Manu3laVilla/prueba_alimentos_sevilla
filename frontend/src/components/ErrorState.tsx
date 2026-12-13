export function ErrorState({
  mensaje,
  onReintentar,
}: {
  mensaje: string
  onReintentar: () => void
}) {
  return (
    <div className="estado-pantalla estado-pantalla--error" role="alert">
      <p className="estado-pantalla__texto">{mensaje}</p>
      <button type="button" className="boton boton--secundario" onClick={onReintentar}>
        Reintentar
      </button>
    </div>
  )
}