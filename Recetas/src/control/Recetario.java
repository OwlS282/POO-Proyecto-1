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
Clase: Recetario
	........
*/

package control;

import logic.Dificultad;
import logic.Cantidades;
import logic.Ingrediente;
import logic.Necesario;
import logic.Receta;
import logic.Utensilio;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;

public class Recetario implements Serializable {
	// Atributos
	private static final long serialVersionUID = 1L;
	private static final String dataFileName = "datos.dat";
	private static Recetario instance;
	private Set<String> etiquetas;
	private List<Receta> recetas;
	private Set<Ingrediente> alacena;
	private Set<Utensilio> instrumentos;
	private transient boolean cargaFallida;

	// Constructor, instancia y guardado y cargado de datos
	private Recetario() {
		etiquetas = new TreeSet<>();
		recetas = new LinkedList<>();
		alacena = new TreeSet<>();
		instrumentos = new TreeSet<>();
	}

	public static Recetario getInstance() {
		if (instance == null) {
			instance = new Recetario();
		}
		return instance;
	}

	public void cargarDatos() throws IOException, ClassNotFoundException {
		Path archivo = Path.of(dataFileName);
		if (Files.notExists(archivo)) {
			cargaFallida = false;
			return;
		}
		try (ObjectInputStream stream = new ObjectInputStream(Files.newInputStream(archivo))) {
			if (!(stream.readObject() instanceof Recetario cargado)) {
				throw new IOException("El archivo no contiene un recetario válido.");
			}
			if (cargado.alacena == null || cargado.instrumentos == null || cargado.recetas == null) {
				throw new IOException("El archivo contiene datos incompletos.");
			}
			cargado.reordenarNecesarios();
			cargado.actualizarEtiquetas();
			// Restaurar campos mantiene válidas las referencias existentes al singleton.
			alacena = cargado.alacena;
			instrumentos = cargado.instrumentos;
			recetas = cargado.recetas;
			etiquetas = cargado.etiquetas;
			cargaFallida = false;
		} catch (IOException | ClassNotFoundException exc) {
			cargaFallida = true;
			throw exc;
		} catch (RuntimeException exc) {
			cargaFallida = true;
			throw new IOException("El archivo contiene datos inválidos.", exc);
		}
	}

	public void guardarDatos() throws IOException {
		if (cargaFallida) throw new IOException("No se sobrescribirá el archivo cuya carga falló.");
		Path destino = Path.of(dataFileName).toAbsolutePath();
		Path temporal = Files.createTempFile(destino.getParent(), "recetario-", ".tmp");
		try {
			try (ObjectOutputStream stream = new ObjectOutputStream(Files.newOutputStream(temporal))) {
				stream.writeObject(this);
			}
			if (Files.exists(destino)) {
				Files.copy(destino, destino.resolveSibling(dataFileName + ".bak"), StandardCopyOption.REPLACE_EXISTING);
			}
			try {
				Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException exc) {
				Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temporal);
		}
	}

	// Setters
	public void setAlacena(Set<Ingrediente> alacena) {
		this.alacena = alacena;
	}

	public void setInstrumentos(Set<Utensilio> instrumentos) {
		this.instrumentos = instrumentos;
	}

	public void setRecetas(List<Receta> recetas) {
		this.recetas = recetas;
	}

	public void setEtiquetas(Set<String> etiquetas) {
		this.etiquetas = etiquetas;
	}

	// Adicionales
	public List<Receta> queCocinar() {
		List<Receta> posiblesRecetas = new ArrayList<>(recetas);
		posiblesRecetas.sort(Comparator
				.comparingInt((Receta r) -> r.ingredientesFaltantes() + r.utensiliosFaltantes())
				.thenComparing(Receta::getNombre, String.CASE_INSENSITIVE_ORDER));
		return posiblesRecetas;
	}

	public void MarcarDisponibilidad(Necesario necesario, boolean disponibilidad) {
		necesario.setDisponibilidad(disponibilidad);
	}

	// Filtrados
	public static final String DURACION_CORTA = "Menos de 30 minutos";
	public static final String DURACION_MEDIA = "Entre 30 y 60 minutos";
	public static final String DURACION_LARGA = "Más de 60 minutos";

	/** Filtros combinables; null significa no filtrar. El modelo guarda horas. */
	public List<Receta> filtrarRecetas(String duracion, Dificultad dificultad, String etiqueta) {
		List<Receta> filtrado = queCocinar();
		if (duracion != null) {
			String criterio = duracion.trim().toLowerCase(Locale.ROOT);
			if (!criterio.equals(DURACION_CORTA.toLowerCase(Locale.ROOT))
					&& !criterio.equals(DURACION_MEDIA.toLowerCase(Locale.ROOT))
					&& !criterio.equals(DURACION_LARGA.toLowerCase(Locale.ROOT))) {
				throw new IllegalArgumentException("Criterio de duración desconocido: " + duracion);
			}
			filtrado.removeIf(r -> {
				Double horas = r.getDuracion();
				if (horas == null || !Double.isFinite(horas)) return true;
				if (criterio.equals(DURACION_CORTA.toLowerCase(Locale.ROOT))) return horas >= 0.5;
				if (criterio.equals(DURACION_MEDIA.toLowerCase(Locale.ROOT))) return horas < 0.5 || horas > 1.0;
				return horas <= 1.0;
			});
		}
		if (dificultad != null) filtrado.removeIf(r -> r.getDificultad() != dificultad);
		if (etiqueta != null) filtrado.removeIf(r -> !r.getEtiquetas().contains(etiqueta));
		return filtrado;
	}

	public List<Receta> filtradoDuracion(String criterio) {
		return filtrarRecetas(criterio, null, null);
	}

	public List<Receta> filtradoDificultad(Dificultad criterio) {
		return filtrarRecetas(null, criterio, null);
	}

	public List<Receta> filtradoEtiquetas(TreeSet<String> criterio) {
		List<Receta> filtrado = queCocinar();
		if (criterio != null) filtrado.removeIf(r -> !r.getEtiquetas().containsAll(criterio));
		return filtrado;
	}

	// Métodos relacionados con Ingredientes
	public Set<Ingrediente> getIngredientes() {
		return alacena;
	}
	public Ingrediente getIngrediente(String nombre) throws Exception{
		for (Ingrediente i : this.alacena){
			if (i.getNombre().trim().equalsIgnoreCase(nombre.trim())){
				return i;
			}
		}

		throw new Exception ("Ningun ingrediente registrado contiene el nombre: " + nombre);
	}

	public void agregarIngrediente(String nombre, Boolean disponibilidad) {
		nombre = validarNecesario(null, nombre, disponibilidad, alacena);
		Ingrediente i = new Ingrediente(nombre, disponibilidad);
		alacena.add(i);
	}

	public void editarIngrediente(Ingrediente ingrediente, String nombre, Boolean disponibilidad) {
		nombre = validarNecesario(ingrediente, nombre, disponibilidad, alacena);
		ingrediente.setNombre(nombre);
		ingrediente.setDisponibilidad(disponibilidad);
		reordenarNecesarios();
	}

	public void eliminarIngrediente(Ingrediente ingrediente) {
		for (Receta receta : recetas) {
			for (Cantidades cantidad : receta.getIngredientes()) {
				if (cantidad.getIngrediente().equals(ingrediente)) {
					throw new IllegalArgumentException("No se puede eliminar: se utiliza en la receta «" + receta.getNombre() + "».");
				}
			}
		}
		alacena.remove(ingrediente);
	}

	// Métodos relacionados con Utensilios
	public Set<Utensilio> getUtensilios() { return instrumentos; }
	public Utensilio getUtensilio(String nombre) throws Exception{
		for (Utensilio u : this.instrumentos){
			if (u.getNombre().trim().equalsIgnoreCase(nombre.trim())){
				return u;
			}
		}

		throw new Exception("Ningun utensilio registrado contiene el nombre: " + nombre);
	}

	public void agregarInstrumento(String nombre, Boolean disponibilidad) {
		nombre = validarNecesario(null, nombre, disponibilidad, instrumentos);
		Utensilio u = new Utensilio(nombre, disponibilidad);
		instrumentos.add(u);
	}

	public void editarInstrumento(Utensilio utensilio, String nombre, Boolean disponibilidad) {
		nombre = validarNecesario(utensilio, nombre, disponibilidad, instrumentos);
		utensilio.setNombre(nombre);
		utensilio.setDisponibilidad(disponibilidad);
		reordenarNecesarios();
	}

	public void eliminarInstrumento(Utensilio utensilio) {
		for (Receta receta : recetas) {
			if (receta.getUtensilios().contains(utensilio)) {
				throw new IllegalArgumentException("No se puede eliminar: se utiliza en la receta «" + receta.getNombre() + "».");
			}
		}
		instrumentos.remove(utensilio);
	}

	private String validarNecesario(Necesario original, String nombre, Boolean disponibilidad,
			Set<? extends Necesario> catalogo) {
		if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("El nombre es obligatorio.");
		if (disponibilidad == null) throw new IllegalArgumentException("Indique la disponibilidad.");
		boolean registrado = original == null;
		for (Necesario existente : catalogo) {
			if (existente == original) registrado = true;
			else if (existente.getNombre().trim().equalsIgnoreCase(nombre.trim())) {
				throw new IllegalArgumentException("Ya existe un elemento con ese nombre.");
			}
		}
		if (!registrado) throw new IllegalArgumentException("El elemento ya no está registrado.");
		return nombre.trim();
	}

	private void reordenarNecesarios() {
		reordenar(alacena);
		reordenar(instrumentos);
		for (Receta receta : recetas) {
			reordenar(receta.getUtensilios());
		}
	}

	private <T extends Necesario> void reordenar(Set<T> elementos) {
		// ArrayList fuerza a comparar otra vez y evita conservar el orden roto de un TreeSet.
		Set<T> ordenados = new TreeSet<>(new ArrayList<>(elementos));
		if (ordenados.size() != elementos.size()) throw new IllegalArgumentException("Hay nombres duplicados en el inventario.");
		elementos.clear();
		elementos.addAll(ordenados);
	}

	// Métodos relacionados con Recetas
	public List<Receta> getRecetas() {
		return recetas;
	}
	public Receta getReceta(String nombre) throws Exception {
		for (Receta r : this.recetas){
			if (r.getNombre().equals(nombre)){
				return r;
			}
		}

		throw new Exception("Ninguna receta registrada contiene el nombre: " + nombre);
	}

	public void verReceta() {
		for (Receta r : recetas) {
			r.toString();
		}
	}

	public void agregarReceta(String nombre, Integer porciones, String descripcion, Double duracion,
			Dificultad dificultad) {
		Receta r = new Receta(nombre, porciones, descripcion, duracion, dificultad);
		// Esta firma no recibe ingredientes: no puede registrar una receta incompleta.
		guardarReceta(null, r);
	}

	public void editarReceta(Receta receta, String nombre, Integer porciones, String descripción, Double duracion,
			Dificultad dificultad) {
		Receta borrador = new Receta(nombre, porciones, descripción, duracion, dificultad);
		borrador.setIngredientes(receta.getIngredientes());
		borrador.setUtensilios(receta.getUtensilios());
		borrador.setEtiquetas(receta.getEtiquetas());
		borrador.setFotos(receta.getFotos());
		guardarReceta(receta, borrador);
	}

	public void eliminarReceta(Receta receta) {
		recetas.remove(receta);
		actualizarEtiquetas();
	}

	/** Confirma un borrador completo. original == null crea; editar conserva identidad. */
	public Receta guardarReceta(Receta original, Receta borrador) {
		if (borrador == null) throw new IllegalArgumentException("Faltan los datos de la receta.");
		if (original != null && !recetas.contains(original)) {
			throw new IllegalArgumentException("La receta que se desea editar ya no está registrada.");
		}
		String nombre = borrador.getNombre().trim();
		for (Receta existente : recetas) {
			if (existente != original && existente.getNombre().trim().equalsIgnoreCase(nombre)) {
				throw new IllegalArgumentException("Ya existe una receta con ese nombre.");
			}
		}
		Double horas = borrador.getDuracion();
		if (horas != null && !Double.isFinite(horas)) {
			throw new IllegalArgumentException("La duración debe ser un número finito de horas.");
		}
		Receta validada = new Receta(nombre, borrador.getPorciones(), borrador.getDescripcion().trim(),
				horas, borrador.getDificultad());
		if (borrador.getIngredientes() == null || borrador.getIngredientes().isEmpty()) {
			throw new IllegalArgumentException("La receta debe tener al menos un ingrediente con su cantidad.");
		}
		for (Cantidades cantidad : borrador.getIngredientes()) {
			if (cantidad == null) throw new IllegalArgumentException("Ingrediente inválido.");
			Ingrediente registrado = null;
			for (Ingrediente i : alacena) if (i == cantidad.getIngrediente()) registrado = i;
			if (registrado == null) throw new IllegalArgumentException("El ingrediente ya no existe en la alacena.");
			validada.agregarIngrediente(registrado, cantidad.getCantidad().trim());
		}
		if (borrador.getUtensilios() == null || borrador.getEtiquetas() == null || borrador.getFotos() == null) {
			throw new IllegalArgumentException("Las listas de utensilios, etiquetas y fotos no pueden ser nulas.");
		}
		for (Utensilio utensilio : borrador.getUtensilios()) {
			boolean registrado = false;
			for (Utensilio u : instrumentos) if (u == utensilio) registrado = true;
			if (!registrado) throw new IllegalArgumentException("El utensilio ya no existe en la cocina.");
			validada.agregarUtensilio(utensilio);
		}
		for (String etiqueta : borrador.getEtiquetas()) validada.agregarEtiqueta(etiqueta.trim());
		for (String foto : borrador.getFotos()) validada.agregarFoto(foto);
		if (original == null) {
			recetas.add(validada);
			original = validada;
		} else {
			// Todo el borrador ya fue validado antes de modificar el objeto registrado.
			original.setNombre(validada.getNombre());
			original.setPorciones(validada.getPorciones());
			original.setDescripcion(validada.getDescripcion());
			original.setDuracion(validada.getDuracion());
			original.setDificultad(validada.getDificultad());
			original.setIngredientes(validada.getIngredientes());
			original.setUtensilios(validada.getUtensilios());
			original.setEtiquetas(validada.getEtiquetas());
			original.setFotos(validada.getFotos());
		}
		actualizarEtiquetas();
		return original;
	}

	private void actualizarEtiquetas() {
		Set<String> utilizadas = new TreeSet<>();
		for (Receta r : recetas) utilizadas.addAll(r.getEtiquetas());
		etiquetas = utilizadas;
	}

	// Métodos relacionados con Etiqueta
	public Set<String> verEtiquetas() {
		actualizarEtiquetas();
		return new TreeSet<>(etiquetas);
	}

	public void agregarEtiqueta(String etiqueta) {
		etiquetas.add(etiqueta);
	}

	public void eliminarEtiqueta(String etiqueta) {
		etiquetas.remove(etiqueta);
	}

	// Métodos relacionados con Foto
	public void agregarFoto(String foto, Receta receta) {
		receta.agregarFoto(foto);
	}

	public void eliminarFoto(String foto, Receta receta) {
		receta.borrarFoto(foto);
	}

}
