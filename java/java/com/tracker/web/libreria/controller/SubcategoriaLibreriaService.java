package com.tracker.web.libreria.controller;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

/**
 * Logica de las subcategorias creadas por usuarios.
 * Solo crea y lista: no hay borrado ni edicion.
 */
@Service
public class SubcategoriaLibreriaService {

	/**
	 * Categorias principales donde se puede crear una subcategoria.
	 * Clave = prefijo del codigo; valor = texto visible.
	 * Coinciden con las carpetas de primer nivel del arbol (libreria_home_cat.html).
	 */
	public static final Map<String, String> CATEGORIAS_PADRE;
	static {
		Map<String, String> m = new LinkedHashMap<String, String>();
		m.put("planificacion", "PLANIFICACION");
		m.put("optimizacion", "OPTIMIZACION");
		m.put("regulatorio", "REGULATORIO");
		m.put("sol_privada", "PROYECTOS CORP.");
		CATEGORIAS_PADRE = Collections.unmodifiableMap(m);
	}

	/** Codigos que ya usan las categorias fijas de los HTML: una subcategoria nueva no puede reutilizarlos. */
	private static final Set<String> CODIGOS_FIJOS = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
			"planificacion", "planificacion-1", "planificacion-2", "planificacion-3", "planificacion-4",
			"optimizacion", "optimizacion-1", "optimizacion-2",
			"regulatorio", "regulatorio-1", "regulatorio-2",
			"reportes", "datasheet", "otros",
			"coi_4g", "coi_5g", "revisado_coi_4g", "revisado_coi_5g", "fvt_5g", "proyectos_tecnicos_5g",
			"sol_privada-1", "sol_privada-2", "sol_privada-3", "sol_privada-4",
			"sol_privada-5", "sol_privada-6", "sol_privada-7")));

	private static final int NOMBRE_MIN = 2;
	private static final int NOMBRE_MAX = 80;
	private static final int SLUG_MAX = 60;

	/** Letras (con tildes), numeros, espacios y puntuacion basica. */
	private static final String NOMBRE_PERMITIDO = "[\\p{L}\\p{N} &.,()_/-]+";

	@Autowired
	private SubcategoriaLibreriaRepository repository;

	public List<SubcategoriaLibreria> listar() {
		return repository.findAllByOrderByCategoriaPadreAscNombreAsc();
	}

	/** Agrega al modelo lo que necesitan los HTML: "subcategorias" y "categoriasPadre". */
	public void cargarEnModelo(Model model) {
		model.addAttribute("subcategorias", listar());
		model.addAttribute("categoriasPadre", CATEGORIAS_PADRE);
	}

	/**
	 * Crea una subcategoria nueva.
	 * @throws IllegalArgumentException con un mensaje para el usuario si los datos no son validos o ya existe.
	 */
	public SubcategoriaLibreria crear(String categoriaPadre, String nombre, String usuario) {
		String padre = categoriaPadre == null ? "" : categoriaPadre.trim();
		if (!CATEGORIAS_PADRE.containsKey(padre)) {
			throw new IllegalArgumentException("Elige una categoría principal válida.");
		}

		String nombreLimpio = nombre == null ? "" : nombre.trim().replaceAll("\\s+", " ");
		if (nombreLimpio.length() < NOMBRE_MIN || nombreLimpio.length() > NOMBRE_MAX) {
			throw new IllegalArgumentException(
					"El nombre debe tener entre " + NOMBRE_MIN + " y " + NOMBRE_MAX + " caracteres.");
		}
		if (!nombreLimpio.matches(NOMBRE_PERMITIDO)) {
			throw new IllegalArgumentException(
					"El nombre solo puede tener letras, números, espacios y los signos & . , ( ) _ / -");
		}

		String slug = slug(nombreLimpio);
		if (slug.isEmpty()) {
			throw new IllegalArgumentException("El nombre debe tener al menos una letra o número.");
		}

		String codigo = padre + "-" + slug;
		String yaExiste = "Ya existe la subcategoría \"" + nombreLimpio + "\" en "
				+ CATEGORIAS_PADRE.get(padre) + ".";
		if (CODIGOS_FIJOS.contains(codigo) || repository.countByCodigo(codigo) > 0) {
			throw new IllegalArgumentException(yaExiste);
		}

		SubcategoriaLibreria s = new SubcategoriaLibreria();
		s.setCodigo(codigo);
		s.setNombre(nombreLimpio);
		s.setCategoriaPadre(padre);
		s.setUsuarioCreacion(usuario);
		s.setFechaCreacion(new Date());

		try {
			return repository.save(s);
		} catch (DataIntegrityViolationException e) {
			// Otro usuario la creo al mismo tiempo (restriccion UNIQUE del codigo)
			throw new IllegalArgumentException(yaExiste);
		}
	}

	/** "Localidades y Tramos Viales" -> "localidades_y_tramos_viales" */
	static String slug(String texto) {
		String s = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
		s = s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
		if (s.length() > SLUG_MAX) {
			s = s.substring(0, SLUG_MAX).replaceAll("_+$", "");
		}
		return s;
	}

	/**
	 * La categoria se usa como carpeta en disco al subir archivos
	 * (/uploads/archivador_cargas/{categoria}/...), asi que se bloquea
	 * cualquier valor que pueda salirse de esa carpeta.
	 * Se permite "/" porque libreria_cat_1 y libreria_cat_2 usan rutas tipo "a/b".
	 */
	public static boolean esCategoriaSegura(String categoria) {
		if (categoria == null) {
			return false;
		}
		String c = categoria.trim();
		return !c.isEmpty()
				&& c.length() <= 200
				&& !c.startsWith("/")
				&& !c.contains("..")
				&& !c.contains("\\")
				&& !c.contains(":")
				&& c.indexOf('\0') < 0;
	}
}
