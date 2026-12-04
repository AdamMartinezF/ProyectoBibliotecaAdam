package com.mycompany.proyectobibliotecaadam.Modelo;
import java.util.Set;
import java.util.TreeSet;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Catálogo de la biblioteca. Los datos solo existen en memoria. */
public class Biblioteca {

    private final ObservableList<Libro> libros = FXCollections.observableArrayList();

    /** @return la lista observable de libros: avisa cuando se añade o se quita uno */
    public ObservableList<Libro> getLibros() {
        return libros;
    }

    /** @return false si es null o ya existe un libro con el mismo título y autor */
    public boolean agregar(Libro libro) {
        if (libro == null || existe(libro.getTitulo(), libro.getAutor())) {
            return false;
        }
        return libros.add(libro);
    }

    /** @return true si hay un libro con ese título y autor (sin distinguir mayúsculas) */
    public boolean existe(String titulo, String autor) {
        return libros.stream().anyMatch(l ->
                l.getTitulo().equalsIgnoreCase(titulo.trim())
                && l.getAutor().equalsIgnoreCase(autor.trim()));
    }

    public boolean eliminar(Libro libro) {
        return libros.remove(libro);
    }

    /** @return géneros sin repetir, en orden alfabético */
    public Set<String> generos() {
        Set<String> generos = new TreeSet<>();
        for (Libro libro : libros) {
            generos.add(libro.getGenero());
        }
        return generos;
    }

    /** @return un catálogo de ejemplo para arrancar la aplicación */
    public static Biblioteca conDatosDeEjemplo() {
        Biblioteca b = new Biblioteca();
        b.agregar(new Libro("El Quijote", "Miguel de Cervantes", 1605, 1250, "novela", true));
        b.agregar(new Libro("La casa de Bernarda Alba", "Federico García Lorca", 1945, 120, "teatro", false));
        b.agregar(new Libro("Niebla", "Miguel de Unamuno", 1914, 280, "novela", true));
        b.agregar(new Libro("El imperio final", "Brandon Sanderson", 2006, 672, "fantasía", true));
        b.agregar(new Libro("El pozo de la ascensión", "Brandon Sanderson", 2007, 800, "fantasía", false));
        b.agregar(new Libro("El héroe de las eras", "Brandon Sanderson", 2008, 768, "fantasía", true));
        b.agregar(new Libro("1984", "George Orwell", 1949, 326, "ciencia ficción", false));
        b.agregar(new Libro("Harry Potter y la piedra filosofal", "J.K.Rowling", 1997, 256, "fantasía", false));
        b.agregar(new Libro("Hamlet", "William Shakespeare", 1603, 340, "teatro", true));
        b.agregar(new Libro("Bodas de sangre", "Federico García Lorca", 1933, 160, "teatro", false));
        b.agregar(new Libro("El laberinto de la soledad", "Octavio Paz", 1950, 350, "ensayo", true));
        b.agregar(new Libro("Sapiens", "Yuval Noah Harari", 2011, 496, "ensayo", true));
        return b;
    }
}