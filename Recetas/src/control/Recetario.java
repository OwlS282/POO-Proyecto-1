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

import logic.Cantidades;
import logic.Dificultad;
import logic.Ingrediente;
import logic.Necesario;
import logic.Receta;
import logic.Utensilio;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Recetario implements Serializable {
	// Atributos
	private static final long serialVersionUID = 1L;
	private static final String dataFileName = "datos.dat";
	private static Recetario instance;
	private List<Receta> recetas;
	private Set<Ingrediente> alacena;
	private Set<Utensilio> instrumentos;

	// Constructor, instancia y guardado y cargado de datos
	    private Recetario()
    {
        instance = null;
        recetas = new LinkedList<>();
        alacena = new TreeSet<>();
        instrumentos = new TreeSet<>();
    }
    
    public static Recetario getInstance()
    {
        if (instance == null)
            instance = new Recetario();
        return instance;
    }
    
    public void cargarDatos() throws IOException, ClassNotFoundException
    {
        File dataFile = new File(dataFileName);
        if (!dataFile.exists()) 
        {
            return;
        }
        FileInputStream file = new FileInputStream(dataFileName);
        ObjectInputStream stream = new ObjectInputStream(file);
        instance = (Recetario)stream.readObject();
        stream.close();
        file.close();
    }
    public void guardarDatos() throws IOException
    {
        FileOutputStream file = new FileOutputStream(dataFileName);
        ObjectOutputStream stream = new ObjectOutputStream(file);
        stream.writeObject(instance);
        stream.close();
        file.close();
    }
    
    
    //Setters
    public void setAlacena(Set<Ingrediente> alacena)
    {
        this.alacena = alacena;
    }
    public void setInstrumentos(Set<Utensilio> instrumentos)
    {
        this.instrumentos = instrumentos;
    }
    public void setRecetas(List<Receta> recetas)
    {
        this.recetas = recetas;
    }

    
    
    
    //Adicionales
    public List<Receta> queCocinar() throws Exception
    {
         if (recetas.isEmpty())
            throw new Exception ("No hay recetas en el sistema");
        List<Receta> posiblesRecetas = ordenarPorDisponibilidad(recetas);
        return posiblesRecetas;
    }
    public void marcarDisponibilidad(Necesario necesario, boolean disponibilidad)
    {
        necesario.setDisponibilidad(disponibilidad);
    }
    private List<Receta> ordenarPorDisponibilidad(List<Receta> recetasFiltradas)
    {
        List<Receta> disponibles = new LinkedList<>();
        for (int i = 0; !(disponibles.size() == recetasFiltradas.size()); i++)
            for (Receta r : recetasFiltradas)
                if (r.ingredientesFaltantes() + r.utensiliosFaltantes() == i)
                    disponibles.add(r);
        return disponibles;
    }
    
    
    
    //Filtrados 
    public List<Receta> filtradoDuracion(String criterio) throws Exception
    {
        if (recetas.isEmpty())
            throw new Exception ("No hay recetas en el sistema");

        List<Receta> filtrado = new LinkedList<>();
        for (Receta r : recetas)
        {
            if (r.getDuracion()==null)
                continue;
            Double d = r.getDuracion() * 60;
            if ((criterio.equalsIgnoreCase("menos de 30 minutos") )&& (d < 30))
                 filtrado.add(r);
             else if ((criterio.equalsIgnoreCase("entre 30 y 60 minutos") ) && (d >= 30) && (d <= 60))
                 filtrado.add(r);
             else if ((criterio.equalsIgnoreCase("más de 60 minutos") ) && (d > 60))
                 filtrado.add(r);
        }
         return ordenarPorDisponibilidad(filtrado);
     }
    
    public List<Receta> filtradoDificultad(Dificultad criterio) throws Exception
    {
         if (recetas.isEmpty())
            throw new Exception ("No hay recetas en el sistema");
         List<Receta> filtrado = new LinkedList<>();
         for (Receta r : recetas)
             if (r.getDificultad() == criterio)
                 filtrado.add(r);
        return ordenarPorDisponibilidad(filtrado);
    }
    public List<Receta> filtradoEtiquetas(Set<String> criterio) throws Exception
    {
         if (recetas.isEmpty())
            throw new Exception ("No hay recetas en el sistema");
         List<Receta> filtrado = new LinkedList<>();
         for (String e : criterio)
             for (Receta r : recetas)
                 if ((r.getEtiquetas().contains(e) && !filtrado.contains(r)))
                     filtrado.add(r);
        return ordenarPorDisponibilidad(filtrado);
    }
    
    
    //Métodos relacionados con Ingredientes
    public Set<Ingrediente> verAlacena()
    {
        return alacena;
    }
    public void agregarIngrediente(String nombre, boolean disponibilidad) throws Exception
    {
        for (Ingrediente i : alacena)
            if (i.getNombre().equalsIgnoreCase(nombre))
                throw new Exception ("Ingrediente ya existente");
        Ingrediente i = new Ingrediente(nombre, disponibilidad);
        alacena.add(i);
    }
    public void editarIngrediente(Ingrediente ingrediente, String nombre, boolean disponibilidad) throws Exception
    {
        if (!alacena.contains(ingrediente))
            throw new Exception ("El ingrediente no existe");
        for (Ingrediente i : alacena)
            if (!(ingrediente == i) && (i.getNombre().equalsIgnoreCase(nombre)))
            throw new Exception ("El nombre ya está ocupado");
        for (Ingrediente i : alacena)
            if (i.equals(ingrediente))
            {
                alacena.remove(i);
                i.setNombre(nombre);
                i.setDisponibilidad(disponibilidad);
                alacena.add(i);
                return;
            }
    }
    public void eliminarIngrediente(Ingrediente ingrediente) throws Exception
    {
        if (!alacena.contains(ingrediente))
            throw new Exception ("El ingrediente no existe");
        for (Receta r : recetas)
        {
          List<Ingrediente> ingredientes = r.getIngrediente();
          if (ingredientes.contains(ingrediente))
              throw new Exception ("No se puede borrar el ingrediente: alguna receta lo utiliza");
        }
        alacena.remove(ingrediente);
    }
    

    //Métodos relacionados con Utensilios
    public Set<Utensilio> verInstrumento()
    {
        return instrumentos;
    }
    public void agregarInstrumento(String nombre, boolean disponibilidad) throws Exception
    {
        for (Utensilio u : instrumentos)
            if (u.getNombre().equalsIgnoreCase(nombre))
                throw new Exception ("Instrumento ya existente");
        Utensilio u = new Utensilio(nombre, disponibilidad);
        instrumentos.add(u);
    }
    public void editarInstrumento(Utensilio utensilio, String nombre, boolean disponibilidad) throws Exception
    {
        if (!instrumentos.contains(utensilio))
            throw new Exception ("El instrumeto no existe");
        for (Utensilio u : instrumentos)
            if (!(utensilio == u) && u.getNombre().equalsIgnoreCase(nombre))
                throw new Exception ("El nombre ya está ocupado");
        List<Receta> usanUtensilio = new LinkedList<>();
        for (Receta r : recetas)
        {
            if (r.getUtensilios().remove(utensilio))
                usanUtensilio.add(r);
        }
        for (Utensilio u : instrumentos)
            if (u.equals(utensilio))
            {
                instrumentos.remove(u);
                u.setNombre(nombre);
                u.setDisponibilidad(disponibilidad);
                instrumentos.add(u);
                for (Receta r : usanUtensilio)
                    r.getUtensilios().add(u);
                    
                return;
            }
    }
    public void eliminarInstrumento(Utensilio utensilio) throws Exception
    {
        if (!instrumentos.contains(utensilio))
            throw new Exception ("El instrumento no existe");
        for (Receta r : recetas)
        {
            Set<Utensilio> u = r.getUtensilios();
            if (u.contains(utensilio))
                throw new Exception("No se puede borrar el utensilio: alguna receta lo utiliza");
        }
        instrumentos.remove(utensilio);
    }
    
    
    //Métodos relacionados con Recetas
    public List<Receta> verRecetas()
    {
        Collections.sort(recetas);
        return recetas;
    }
    public Receta verReceta(String nombre) throws Exception
    {
        for (Receta r : recetas)
            if (r.getNombre().equalsIgnoreCase(nombre))
                return r;
        throw new Exception ("La receta no existe");
        
    }
    public void agregarReceta(String nombre, Integer porciones, String descripcion, Double duracion, Dificultad dificultad, List<Cantidades> ingredientes, Set<Utensilio> utensilios) throws Exception  
    {
        if (ingredientes.isEmpty())
            throw new Exception ("La receta debe tener al menos un ingrediente");
        for (Receta r : recetas)
            if (r.getNombre().equalsIgnoreCase(nombre))
                throw new Exception ("La receta ya existe");
        Receta r = new Receta(nombre, porciones, descripcion, duracion, dificultad);
        r.setIngredientes(ingredientes);
        r.setUtensilios(utensilios);
        recetas.add(r);
    }
    public void editarReceta(Receta receta, String nombre, Integer porciones, String descripción, Double duracion,  Dificultad dificultad, List<Cantidades> ingredientes, Set<Utensilio> utensilios) throws Exception  
    {
        if (ingredientes.isEmpty())
            throw new Exception ("La receta debe tener al menos un ingrediente");
        for (Receta r : recetas)
            if (!(r == receta) && r.getNombre().equalsIgnoreCase(nombre))
                throw new Exception ("El nombre de la receta ya está ocupado");
        receta.setDescripcion(descripción);
        receta.setNombre(nombre);
        receta.setDificultad(dificultad);
        receta.setPorciones(porciones);
        receta.setDuracion(duracion);
        receta.setIngredientes(ingredientes);
        receta.setUtensilios(utensilios);
    }
    public void eliminarReceta(Receta receta) throws Exception
   {
       if (!recetas.contains(receta))
           throw new Exception ("La receta no existe");
       recetas.remove(receta);
   }
    
    
     //Métodos relacionados con Etiqueta
       public Set<String> verEtiquetas()
    {
        Set<String>etiquetas = new TreeSet<>();
        for (Receta r : recetas)
            etiquetas.addAll(r.getEtiquetas());
        return etiquetas;
    }
    public void agregarEtiqueta(String etiqueta, Receta receta)
    {
        receta.agregarEtiqueta(etiqueta);
    }
    public void eliminarEtiqueta(String etiqueta, Receta receta)
   {
        receta.borrarEtiqueta(etiqueta);
   }
 
    
     //Métodos relacionados con Foto
    public void agregarFoto(String foto, Receta receta)
    {
        receta.agregarFoto(foto);
    }
    public void eliminarFoto(String foto, Receta receta)
   {
       receta.borrarFoto(foto);
   }
    
    
}
