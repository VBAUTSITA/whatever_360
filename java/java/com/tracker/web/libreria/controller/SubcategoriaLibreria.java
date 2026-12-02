package com.tracker.web.libreria.controller;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * Subcategoria de la libreria creada por un usuario desde la web.
 *
 * El campo "codigo" es el valor que se guarda en Archivado.categoria_libreria
 * cuando se sube un archivo a esta subcategoria.
 *
 * Solo se pueden crear: no existe ningun endpoint ni metodo de repositorio
 * para editarlas o borrarlas (ver SubcategoriaLibreriaRepository).
 *
 * Tabla: ver sql/opti_libreria_subcategoria.sql
 */
@Entity
@Table(name = "opti_libreria_subcategoria")
public class SubcategoriaLibreria {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_subcategoria")
	private Long id;

	/** Valor guardado en categoria_libreria, p.ej. "planificacion-localidades_y_tramos_viales". */
	@Column(name = "codigo_subcategoria", nullable = false, unique = true, length = 120, updatable = false)
	private String codigo;

	/** Nombre visible, p.ej. "Localidades y Tramos Viales". */
	@Column(name = "nombre_subcategoria", nullable = false, length = 80, updatable = false)
	private String nombre;

	/** Clave de la categoria principal (ver SubcategoriaLibreriaService.CATEGORIAS_PADRE). */
	@Column(name = "categoria_padre", nullable = false, length = 40, updatable = false)
	private String categoriaPadre;

	@Column(name = "usuario_creacion", length = 100, updatable = false)
	private String usuarioCreacion;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "fecha_creacion", updatable = false)
	private Date fechaCreacion;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getCategoriaPadre() {
		return categoriaPadre;
	}

	public void setCategoriaPadre(String categoriaPadre) {
		this.categoriaPadre = categoriaPadre;
	}

	public String getUsuarioCreacion() {
		return usuarioCreacion;
	}

	public void setUsuarioCreacion(String usuarioCreacion) {
		this.usuarioCreacion = usuarioCreacion;
	}

	public Date getFechaCreacion() {
		return fechaCreacion;
	}

	public void setFechaCreacion(Date fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}
}
