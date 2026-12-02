package com.tracker.web.libreria.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Alta de subcategorias de la libreria.
 * Solo existe "crear": no hay endpoints para editar ni borrar.
 */
@Controller
@RequestMapping("/archivador/subcategorias")
public class SubcategoriaLibreriaController {

	@Autowired
	private SubcategoriaLibreriaService subcategoriaService;

	@PostMapping("/crear")
	public String crear(
			@RequestParam("categoria_padre") String categoriaPadre,
			@RequestParam("nombre_subcategoria") String nombre,
			@RequestParam(value = "volver", required = false) String volver,
			Principal principal,
			RedirectAttributes redirectAttributes) {

		String usuario = principal != null ? principal.getName() : null;
		try {
			SubcategoriaLibreria creada = subcategoriaService.crear(categoriaPadre, nombre, usuario);
			redirectAttributes.addFlashAttribute("subcatOk",
					"Subcategoría creada: " + creada.getNombre() + ". Ya puedes subir archivos en ella.");
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("subcatError", e.getMessage());
		}
		return "redirect:" + destinoSeguro(volver);
	}

	/** Vuelve a la pagina desde donde se creo, solo si es una pagina de la libreria. */
	private static String destinoSeguro(String volver) {
		if (volver != null && volver.matches("/archivador/[A-Za-z0-9_\\-]+(/[A-Za-z0-9_\\-]+)*")) {
			return volver;
		}
		return "/archivador/listar";
	}
}
