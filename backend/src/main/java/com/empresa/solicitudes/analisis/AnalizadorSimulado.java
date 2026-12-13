package com.empresa.solicitudes.analisis;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.empresa.solicitudes.solicitud.Area;
import com.empresa.solicitudes.solicitud.Prioridad;

@Component
@ConditionalOnProperty(name = "ia.modo", havingValue = "simulado", matchIfMissing = true)
public class AnalizadorSimulado implements AnalizadorSolicitudes {

	private static final String VERSION = "reglas-v1";

	private static final String ORIGEN = "SIMULADO";

	private static final String[] TERMINOS_TECNOLOGIA = {
			"error", "falla", "caido", "sistema", "servidor", "portal", "contrasena", "acceso", "red"
	};

	private static final String[] TERMINOS_FINANZAS = {
			"pago", "cobro", "presupuesto", "reembolso"
	};

	private static final String[] TERMINOS_RRHH = {
			"vacaciones", "nomina", "contrato", "permiso", "incapacidad"
	};

	private static final String[] TERMINOS_OPERACIONES = {
			"inventario", "proveedor", "entrega", "logistica", "mantenimiento"
	};

	@Override
	public ResultadoAnalisis analizar(String titulo, String descripcion, Area areaActual) {
		String texto = normalizar(titulo + " " + descripcion);
		CategoriaRegla categoria = resolverCategoria(texto, areaActual);
		boolean comercial = esComercial(texto);
		Prioridad prioridad = resolverPrioridad(texto, categoria, comercial);
		String impacto = resolverImpacto(prioridad, comercial);
		String accion = resolverAccion(categoria, titulo, descripcion);
		return new ResultadoAnalisis(categoria.etiqueta(), categoria.area(), prioridad, impacto, accion);
	}

	@Override
	public String version() {
		return VERSION;
	}

	@Override
	public String origen() {
		return ORIGEN;
	}

	private static CategoriaRegla resolverCategoria(String texto, Area areaActual) {
		if (coincideAlguno(texto, TERMINOS_TECNOLOGIA)) {
			return new CategoriaRegla("Incidente tecnológico", Area.TECNOLOGIA);
		}
		if (coincideAlguno(texto, TERMINOS_FINANZAS)) {
			return new CategoriaRegla("Solicitud financiera", Area.FINANZAS);
		}
		if (coincideAlguno(texto, TERMINOS_RRHH)) {
			return new CategoriaRegla("Gestión de personal", Area.RECURSOS_HUMANOS);
		}
		if (coincideAlguno(texto, TERMINOS_OPERACIONES)) {
			return new CategoriaRegla("Operación y logística", Area.OPERACIONES);
		}
		return new CategoriaRegla("Consulta general", areaActual);
	}

	private static Prioridad resolverPrioridad(String texto, CategoriaRegla categoria, boolean comercial) {
		if (texto.contains("no funciona")
				|| coincideAlguno(texto, "urgente", "caido", "bloquead")
				|| (categoria.etiqueta().equals("Incidente tecnológico") && comercial)) {
			return Prioridad.ALTA;
		}
		if (coincideAlguno(texto, "lento", "demora", "pronto")) {
			return Prioridad.MEDIA;
		}
		return Prioridad.BAJA;
	}

	private static String resolverImpacto(Prioridad prioridad, boolean comercial) {
		if (comercial) {
			return "Operación comercial";
		}
		return switch (prioridad) {
			case ALTA -> "Operación interna crítica";
			case MEDIA -> "Productividad del equipo";
			case BAJA -> "Sin afectación inmediata";
		};
	}

	private static String resolverAccion(CategoriaRegla categoria, String titulo, String descripcion) {
		return switch (categoria.etiqueta()) {
			case "Incidente tecnológico" -> accionTecnologica(titulo, descripcion);
			case "Solicitud financiera" -> "Validar la información con el equipo de Finanzas";
			case "Gestión de personal" -> "Escalar a Recursos Humanos para su gestión";
			case "Operación y logística" -> "Coordinar con el equipo de Operaciones";
			default -> "Revisar la solicitud y asignar un responsable";
		};
	}

	private static final String[][] TEMAS_ACCION_INCIDENTE = {
			{ "factur", "facturación" },
			{ "correo", "correo" },
			{ "portal", "portal" },
			{ "red", "red" },
			{ "impresor", "impresión" },
	};

	private static String accionTecnologica(String titulo, String descripcion) {
		String tema = resolverTemaAccionIncidente(titulo, descripcion);
		return "Revisar el servicio de " + tema;
	}

	private static String resolverTemaAccionIncidente(String titulo, String descripcion) {
		String tema = buscarTemaAccionIncidente(normalizar(titulo));
		if (tema != null) {
			return tema;
		}
		tema = buscarTemaAccionIncidente(normalizar(descripcion));
		if (tema != null) {
			return tema;
		}
		return "afectado";
	}

	private static String buscarTemaAccionIncidente(String textoNormalizado) {
		for (String[] entrada : TEMAS_ACCION_INCIDENTE) {
			if (coincideTermino(textoNormalizado, entrada[0])) {
				return entrada[1];
			}
		}
		return null;
	}

	private static boolean esComercial(String texto) {
		return texto.contains("factur") || texto.contains("cliente") || texto.contains("venta");
	}

	private static boolean coincideAlguno(String texto, String... terminos) {
		for (String termino : terminos) {
			if (coincideTermino(texto, termino)) {
				return true;
			}
		}
		return false;
	}

	private static boolean coincideTermino(String texto, String termino) {
		Pattern patron = Pattern.compile("\\b" + Pattern.quote(termino) + "(?:\\w*)?\\b");
		return patron.matcher(texto).find();
	}

	static String normalizar(String texto) {
		String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "");
		return sinTildes.toLowerCase(Locale.ROOT);
	}

	private record CategoriaRegla(String etiqueta, Area area) {
	}

}