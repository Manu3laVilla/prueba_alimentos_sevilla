import { useCallback, useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import {
  listarSolicitudes,
  obtenerCatalogos,
  obtenerResumenSolicitudes,
} from '../api/solicitudes'
import { ApiError } from '../api/client'
import { AppLayout } from '../components/AppLayout'
import { BadgeEstado, BadgePrioridad } from '../components/Badge'
import { EmptyState } from '../components/EmptyState'
import type { VarianteVacio } from '../components/emptyTypes'
import { ErrorState } from '../components/ErrorState'
import { Loading } from '../components/Loading'
import type {
  CatalogosResponse,
  FiltrosSolicitudes,
  ResumenIndicadores,
  SolicitudResumen,
} from '../types'
import {
  filtrosDesdeSearchParams,
  searchParamsDesdeFiltros,
  tieneFiltrosActivos,
} from '../utils/filtrosUrl'
import { formatearFecha } from '../utils/fecha'

export function SolicitudesPage() {
  const navigate = useNavigate()
  const ubicacion = useLocation()
  const [searchParams, setSearchParams] = useSearchParams()
  const filtros = filtrosDesdeSearchParams(searchParams)
  const [aviso, setAviso] = useState<string | null>(null)

  const [catalogos, setCatalogos] = useState<CatalogosResponse | null>(null)
  const [resumen, setResumen] = useState<ResumenIndicadores | null>(null)
  const [lista, setLista] = useState<SolicitudResumen[] | null>(null)
  const [cargando, setCargando] = useState(true)
  const [errorCatalogos, setErrorCatalogos] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const estado = ubicacion.state as { aviso?: string } | null
    if (estado?.aviso) {
      setAviso(estado.aviso)
      navigate(ubicacion.pathname + ubicacion.search, { replace: true, state: {} })
    }
  }, [ubicacion.pathname, ubicacion.search, ubicacion.state, navigate])

  useEffect(() => {
    let activo = true
    obtenerCatalogos()
      .then((data) => {
        if (activo) setCatalogos(data)
      })
      .catch((err) => {
        if (!activo) return
        setErrorCatalogos(
          err instanceof ApiError ? err.detail : 'No se pudieron cargar los catálogos',
        )
      })
    return () => {
      activo = false
    }
  }, [])

  const cargar = useCallback(async () => {
    setCargando(true)
    setError(null)
    const filtrosActuales = filtrosDesdeSearchParams(searchParams)
    try {
      const [resumenData, listaData] = await Promise.all([
        obtenerResumenSolicitudes(),
        listarSolicitudes(filtrosActuales),
      ])
      setResumen(resumenData)
      setLista(listaData)
    } catch (err) {
      const mensaje =
        err instanceof ApiError ? err.detail : 'No se pudieron cargar las solicitudes'
      setError(mensaje)
      setLista(null)
    } finally {
      setCargando(false)
    }
  }, [searchParams])

  useEffect(() => {
    void cargar()
  }, [cargar])

  function actualizarFiltro(
    clave: 'estado' | 'prioridad' | 'area',
    valor: string,
  ) {
    const siguientes: FiltrosSolicitudes = { ...filtros }
    if (valor === '') {
      delete siguientes[clave]
    } else if (clave === 'estado') {
      siguientes.estado = valor as FiltrosSolicitudes['estado']
    } else if (clave === 'prioridad') {
      siguientes.prioridad = valor as FiltrosSolicitudes['prioridad']
    } else {
      siguientes.area = valor as FiltrosSolicitudes['area']
    }
    setSearchParams(searchParamsDesdeFiltros(siguientes), { replace: true })
  }

  function limpiarFiltros() {
    setSearchParams({}, { replace: true })
  }

  const hayFiltros = tieneFiltrosActivos(filtros)
  const varianteVacio: VarianteVacio = hayFiltros
    ? 'sin-resultados'
    : 'sin-solicitudes'

  const errorVisible = error ?? errorCatalogos

  return (
    <AppLayout>
      <div className="pagina-solicitudes">
        {aviso ? (
          <div className="aviso aviso--exito" role="status">
            <p>{aviso}</p>
            <button
              type="button"
              className="boton boton--texto"
              onClick={() => setAviso(null)}
            >
              Cerrar
            </button>
          </div>
        ) : null}

        <div className="pagina-solicitudes__encabezado">
          <div>
            <h1 className="pagina-solicitudes__titulo">Solicitudes</h1>
            <p className="pagina-solicitudes__intro">
              Consulta y filtra las solicitudes internas del entorno de demostración.
            </p>
          </div>
          <Link to="/solicitudes/nueva" className="boton boton--primario">
            Nueva solicitud
          </Link>
        </div>

        {resumen ? (
          <section className="indicadores" aria-label="Indicadores generales">
            <article className="indicador">
              <h2 className="indicador__etiqueta">Total de solicitudes</h2>
              <p className="indicador__valor">{resumen.total}</p>
              <p className="indicador__nota">totales generales</p>
            </article>
            <article className="indicador">
              <h2 className="indicador__etiqueta">Pendientes</h2>
              <p className="indicador__valor">{resumen.pendientes}</p>
              <p className="indicador__nota">totales generales</p>
            </article>
          </section>
        ) : null}

        {catalogos ? (
          <section className="filtros" aria-label="Filtros de solicitudes">
            <div className="filtros__grid">
              <label className="campo">
                <span className="campo__etiqueta">Estado</span>
                <select
                  value={filtros.estado ?? ''}
                  onChange={(e) => actualizarFiltro('estado', e.target.value)}
                >
                  <option value="">Todos</option>
                  {catalogos.estados.map((estado) => (
                    <option key={estado} value={estado}>
                      {estado}
                    </option>
                  ))}
                </select>
              </label>
              <label className="campo">
                <span className="campo__etiqueta">Prioridad</span>
                <select
                  value={filtros.prioridad ?? ''}
                  onChange={(e) => actualizarFiltro('prioridad', e.target.value)}
                >
                  <option value="">Todas</option>
                  {catalogos.prioridades.map((prioridad) => (
                    <option key={prioridad} value={prioridad}>
                      {prioridad}
                    </option>
                  ))}
                </select>
              </label>
              <label className="campo">
                <span className="campo__etiqueta">Área</span>
                <select
                  value={filtros.area ?? ''}
                  onChange={(e) => actualizarFiltro('area', e.target.value)}
                >
                  <option value="">Todas</option>
                  {catalogos.areas.map((area) => (
                    <option key={area} value={area}>
                      {area}
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <button
              type="button"
              className="boton boton--secundario"
              onClick={limpiarFiltros}
              disabled={!hayFiltros}
            >
              Limpiar filtros
            </button>
          </section>
        ) : null}

        {cargando ? <Loading texto="Cargando solicitudes…" /> : null}

        {!cargando && errorVisible ? (
          <ErrorState
            mensaje={errorVisible}
            onReintentar={() => void cargar()}
          />
        ) : null}

        {!cargando && !errorVisible && lista && lista.length === 0 ? (
          <EmptyState variante={varianteVacio} />
        ) : null}

        {!cargando && !errorVisible && lista && lista.length > 0 ? (
          <>
            <div className="tabla-solicitudes" role="region" aria-label="Listado en tabla">
              <table>
                <thead>
                  <tr>
                    <th scope="col">Código</th>
                    <th scope="col">Título</th>
                    <th scope="col">Área</th>
                    <th scope="col">Estado</th>
                    <th scope="col">Prioridad</th>
                    <th scope="col">Creada</th>
                  </tr>
                </thead>
                <tbody>
                  {lista.map((solicitud) => (
                    <tr
                      key={solicitud.id}
                      tabIndex={0}
                      className="fila-clicable"
                      onClick={() => navigate(`/solicitudes/${solicitud.id}`)}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter' || e.key === ' ') {
                          e.preventDefault()
                          navigate(`/solicitudes/${solicitud.id}`)
                        }
                      }}
                    >
                      <td>{solicitud.codigo}</td>
                      <td>{solicitud.titulo}</td>
                      <td>{solicitud.area}</td>
                      <td>
                        <BadgeEstado valor={solicitud.estado} />
                      </td>
                      <td>
                        <BadgePrioridad valor={solicitud.prioridad} />
                      </td>
                      <td>{formatearFecha(solicitud.creadoEn)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="tarjetas-solicitudes" aria-label="Listado en tarjetas">
              {lista.map((solicitud) => (
                <article
                  key={solicitud.id}
                  className="tarjeta-solicitud fila-clicable"
                  tabIndex={0}
                  onClick={() => navigate(`/solicitudes/${solicitud.id}`)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' || e.key === ' ') {
                      e.preventDefault()
                      navigate(`/solicitudes/${solicitud.id}`)
                    }
                  }}
                >
                  <header className="tarjeta-solicitud__cabecera">
                    <span className="tarjeta-solicitud__codigo">{solicitud.codigo}</span>
                    <div className="tarjeta-solicitud__badges">
                      <BadgeEstado valor={solicitud.estado} />
                      <BadgePrioridad valor={solicitud.prioridad} />
                    </div>
                  </header>
                  <h2 className="tarjeta-solicitud__titulo">{solicitud.titulo}</h2>
                  <p className="tarjeta-solicitud__meta">
                    {solicitud.area} · {formatearFecha(solicitud.creadoEn)}
                  </p>
                </article>
              ))}
            </div>
          </>
        ) : null}
      </div>
    </AppLayout>
  )
}