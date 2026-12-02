package com.tracker.web.libreria.controller;

import java.util.List;

import org.springframework.data.repository.Repository;

/**
 * Repositorio de subcategorias: solo crear y leer.
 *
 * Extiende Repository (no CrudRepository/JpaRepository) a proposito, para que
 * no exista delete(), deleteById() ni deleteAll(). Las subcategorias creadas
 * por los usuarios no se pueden borrar desde la aplicacion.
 */
public interface SubcategoriaLibreriaRepository extends Repository<SubcategoriaLibreria, Long> {

	SubcategoriaLibreria save(SubcategoriaLibreria subcategoria);

	List<SubcategoriaLibreria> findAllByOrderByCategoriaPadreAscNombreAsc();

	long countByCodigo(String codigo);
}
