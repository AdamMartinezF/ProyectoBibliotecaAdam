package com.mycompany.proyectobibliotecaadam.Controlador;

import com.mycompany.proyectobibliotecaadam.Modelo.Biblioteca;
import com.mycompany.proyectobibliotecaadam.Modelo.Libro;
import com.mycompany.proyectobibliotecaadam.Vista.VistaNuevoLibro;
import java.time.Year;
import javafx.scene.control.Alert;

/** Controlador del diálogo modal para crear y validar un nuevo libro. */
public class ControladorNuevoLibro {

    private final Biblioteca modelo;
    private final VistaNuevoLibro vista;

    /**
     * Crea el controlador y conecta los botones Guardar y Cancelar del diálogo.
     * @param modelo catálogo para comprobar si el libro ya existe
     * @param vista vista del diálogo modal
     */
    public ControladorNuevoLibro(Biblioteca modelo, VistaNuevoLibro vista) {
        this.modelo = modelo;
        this.vista = vista;
        registrarEventos();
    }

    private void registrarEventos() {
        vista.getBtnGuardar().setOnAction(e -> guardarLibro());
        vista.getBtnCancelar().setOnAction(e -> cancelar());
    }

private void guardarLibro() {
        String titulo = vista.getTxtTitulo().getText();
        if (titulo == null || titulo.trim().isEmpty()) {
            mostrarErrorGuardado("Falta el título. Escríbelo para poder guardar.");
            return;
        }

        String autor = vista.getTxtAutor().getText();
        if (autor == null || autor.trim().isEmpty()) {
            mostrarErrorGuardado("Falta el autor. Escríbelo para poder guardar.");
            return;
        }

        String genero = vista.getCmbGenero().getEditor().getText();
        if (genero == null || genero.trim().isEmpty()) {
            genero = vista.getCmbGenero().getValue();
        }
        if (genero == null || genero.trim().isEmpty()) {
            mostrarErrorGuardado("Falta el género. Selecciona o escribe uno para poder guardar.");
            return;
        }

        int anio = vista.getSpnAnio().getValue();
        int anioActual = Year.now().getValue();
        if (anio > anioActual) {
            mostrarErrorGuardado("El año no puede ser posterior a " + anioActual + ". Revísalo para guardar.");
            return;
        }

        int paginas = vista.getSpnPaginas().getValue();
        if (paginas < 1) {
            mostrarErrorGuardado("El número de páginas debe ser al menos 1.");
            return;
        }

        String tituloLimpio = titulo.trim();
        String autorLimpio = autor.trim();
        String generoLimpio = genero.trim();

        if (modelo.existe(tituloLimpio, autorLimpio)) {
            mostrarErrorGuardado(
                    "Ya existe un libro con ese título y autor. Cambia alguno de los datos para guardar."
            );
            return;
        }

        Libro nuevo = new Libro(tituloLimpio, autorLimpio, anio, paginas, generoLimpio, true);
        vista.setLibroCreado(nuevo);
        vista.cerrar();
    }

    // Alerta genérica de error al guardar: solo varía el mensaje final del error
    private void mostrarErrorGuardado(String mensajeError) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.initOwner(vista.getDialogStage());
        alerta.setTitle("Nuevo libro");
        alerta.setHeaderText("No se puede guardar el libro");
        alerta.setContentText(mensajeError);
        alerta.showAndWait();
    }
    
    private void cancelar() {
        vista.setLibroCreado(null);
        vista.cerrar();
    }
}