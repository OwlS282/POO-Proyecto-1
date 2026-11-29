/*
Instituto Tecnologico de Costa Rica

Integrantes:	Owel Jafet Gutiérrez Ortiz,		2026800869
				Miranda Jiménez Alvarado,		2026008616
				Keishiro Gabriel Cubero Abe,	2026091245
				Eduardo Alfonso Moreno Pérez,	2025080891

Profesor : Mauricio Aviles Cisneros

Semana 18 : Proyecto 1 - Sistema de Recetas

Fecha de entrega : 01 / 12 / 2026

*/

/*
Clase: Receta
	........
*/

package logic;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Receta implements Serializable, Comparable<Receta>{

	private static final long serialVersionUID = 1L;
	private String nombre;
	private Integer porciones;
	private String descripcion;
	private List<String> etiquetas;
	private List<String> fotos;
	private Double duracion;
	private Set<Utensilio> utensilios;
	private List<Cantidades> ingredientes;
	private Dificultad dificultad;

	// Válidaciones.

	// Constructor.
	public Receta(String nombre, Integer porciones, String descripcion, Double duracion, Dificultad dificultad) {
		if (nombre == null || nombre.trim().isEmpty()) {
			throw new IllegalArgumentException("Error, nombre de la receta no puede ser nulo ni estar vacío.");
		}
		if (descripcion == null || descripcion.trim().isEmpty()) {
			throw new IllegalArgumentException("Error, descripción de la receta no puede ser nula ni estar vacía.");
		}
		if (dificultad == null) {
			throw new IllegalArgumentException("Error, dificultad de la receta no puede ser nula.");
		}
		if (porciones != null && porciones <= 0) {
			throw new IllegalArgumentException("Error, número de porciones debe ser un valor positivo mayor a cero.");
		}
		if (duracion != null && duracion <= 0.0) {
			throw new IllegalArgumentException("Error, duración de la receta debe ser un valor positivo mayor a cero.");
		}

		this.nombre = nombre;
		this.porciones = porciones;
		this.descripcion = descripcion;
		this.duracion = duracion;
		this.dificultad = dificultad;
		etiquetas = new LinkedList<>();
		fotos = new LinkedList<>();
		ingredientes = new LinkedList<>();
		utensilios = new TreeSet<>();
	}

	// Getters
	public String getNombre() {
		return nombre;
	}

	public Integer getPorciones() {
		return porciones;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public List<String> getEtiquetas() {
		return etiquetas;
	}

	public List<String> getFotos() {
		return fotos;
	}

	public Double getDuracion() {
		return duracion;
	}

	public List<Cantidades> getIngredientes() {
		return ingredientes;
	}
	
	public List<Ingrediente> getIngrediente()
     {
         List<Ingrediente> i = new LinkedList<>();
         for (Cantidades e : ingredientes)
             i.add(e.getIngrediente());
         return i;
     }
	
	public Set<Utensilio> getUtensilios() {
		return utensilios;
	}

	public Dificultad getDificultad() {
		return dificultad;
	}

	// Setters
	public void setNombre(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			throw new IllegalArgumentException("Error, nombre de la receta no puede ser nulo ni estar vacío.");
		}
		this.nombre = nombre;
	}

	public void setPorciones(Integer porciones) {
		if (porciones != null && porciones <= 0) {
			throw new IllegalArgumentException("Error, número de porciones debe ser un valor positivo mayor a cero.");
		}
		this.porciones = porciones;
	}

	public void setDescripcion(String descripcion) {
		if (descripcion == null || descripcion.trim().isEmpty()) {
			throw new IllegalArgumentException("Error, descripción de la receta no puede ser nula ni estar vacía.");
		}
		this.descripcion = descripcion;
	}

	public void setEtiquetas(List<String> etiquetas) {
		this.etiquetas = etiquetas;
	}

	public void setFotos(List<String> fotos) {
		this.fotos = fotos;
	}

	public void setDuracion(Double duracion) {
		if (duracion != null && duracion <= 0.0) {
			throw new IllegalArgumentException("Error, duración de la receta debe ser un valor positivo mayor a cero.");
		}
		this.duracion = duracion;
	}

	public void setIngredientes(List<Cantidades> ingredientes) {
		this.ingredientes = ingredientes;
	}

	public void setUtensilios(Set<Utensilio> utensilios) {
		this.utensilios = utensilios;
	}

	public void setDificultad(Dificultad dificultad) {
		if (dificultad == null) {
			throw new IllegalArgumentException("Error, dificultad de la receta no puede ser nula.");
		}
		this.dificultad = dificultad;
	}

	// Métodos relacionados con Etiqueta
	public void agregarEtiqueta(String etiqueta) {
		if (etiqueta == null || etiqueta.trim().isEmpty()) {
			throw new IllegalArgumentException("Error, etiqueta no puede ser nula ni estar vacía.");
		}
		if (etiquetas.contains(etiqueta)) {
			throw new IllegalArgumentException("Error, etiqueta '" + etiqueta + "' ya existe en la receta.");
		}
		etiquetas.add(etiqueta);
	}

	public void borrarEtiqueta(String etiqueta) {
		etiquetas.remove(etiqueta);
	}

	// Métodos relacionados con Ingredientes
	public void agregarIngrediente(Ingrediente ingrediente, String cantidad) {
		Cantidades newCantidad = new Cantidades(cantidad, ingrediente);
		for (Cantidades c : ingredientes) {
			if (c.getIngrediente().equals(ingrediente)) {
				throw new IllegalArgumentException("Error, ingrediente '" + ingrediente.getNombre() + "' ya está registrado en la receta.");
			}
		}
		ingredientes.add(newCantidad);
	}

	public void borrarIngrediente(Cantidades ingrediente) {
		ingredientes.remove(ingrediente);
	}

	// Métodos relacionados con Utensilios
	public void agregarUtensilio(Utensilio utensilio) {
		if (utensilio == null) {
			throw new IllegalArgumentException("Error, utensilio no puede ser nulo.");
		}
		if (utensilios.contains(utensilio)) {
			throw new IllegalArgumentException("Error, utensilio '" + utensilio.getNombre() + "' ya existe en la receta.");
		}
		utensilios.add(utensilio);
	}

	public void borrarUtensilio(Utensilio utensilio) {
		utensilios.remove(utensilio);
	}

	// Métodos relacionados con Fotos
	public void agregarFoto(String foto) {
		if (foto == null || foto.trim().isEmpty()) {
			throw new IllegalArgumentException("Error, ruta de la foto no puede ser nula ni estar vacía.");
		}
		if (fotos.contains(foto)) {
			throw new IllegalArgumentException("Error, foto especificada ya ha sido agregada a la receta.");
		}
		fotos.add(foto);
	}

	public void borrarFoto(String foto) {
		fotos.remove(foto);
	}

	// Métodos adicionales
	public int ingredientesFaltantes() {
		int faltantes = 0;
		for (Cantidades c : ingredientes) {
			if (c.getIngrediente().getDisponibilidad() == false) {
				faltantes++;
			}
		}
		return faltantes;
	}

	public int utensiliosFaltantes() {
		int faltantes = 0;
		for (Utensilio u : utensilios) {
			if (u.getDisponibilidad() == false) {
				faltantes++;
			}
		}
		return faltantes;
	}

	@Override
	public String toString() {
		return nombre + "  " + "Horas de preparación: " + " " + duracion + " " + "Dificultad: " + dificultad;
	}
	@Override
    public int compareTo(Receta otra) {
        return this.nombre.compareToIgnoreCase(otra.nombre);
    }
}
