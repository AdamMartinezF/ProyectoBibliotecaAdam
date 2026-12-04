package com.mycompany.proyectobibliotecaadam.Controlador;

import com.mycompany.proyectobibliotecaadam.Modelo.Biblioteca;
import com.mycompany.proyectobibliotecaadam.Modelo.Libro;
import com.mycompany.proyectobibliotecaadam.Vista.VistaNuevoLibro;
import com.mycompany.proyectobibliotecaadam.Vista.VistaPrincipal;
import java.util.Optional;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.Alert;
import javafx.stage.WindowEvent;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Toggle;
import javafx.stage.Stage;

/** Controlador principal que coordina el modelo y la vista de la biblioteca. */
public class ControladorPrincipal {

    private final Biblioteca modelo;
    private final VistaPrincipal vista;
    private final Stage stage;
    private final FilteredList<Libro> filtrados;

    /**
     * Crea el controlador principal y conecta los eventos de la vista con el modelo.
     * @param modelo catálogo de libros
     * @param vista vista principal de la aplicación
     * @param stage ventana principal
     */
   public ControladorPrincipal(Biblioteca modelo, VistaPrincipal vista, Stage stage) {
        this.modelo = modelo;
        this.vista = vista;
        this.stage = stage;
        this.filtrados = new FilteredList<>(modelo.getLibros());

        vista.getListaLibros().setItems(filtrados);

        cargarGeneros();
        registrarEventosFiltros();
        registrarEventosSeleccionYAcciones();
        registrarEventosGenerales();
        actualizarLista();
        actualizarEstadoAcciones(null); // Al arrancar no hay libro seleccionado
    }

    // Rellena el ComboBox con "Todos" y los géneros únicos del catálogo ordenados
    private void cargarGeneros() {
        String generoPrevio = vista.getComboGenero().getValue();
        vista.getComboGenero().getItems().clear();
        vista.getComboGenero().getItems().add("Todos");
        vista.getComboGenero().getItems().addAll(modelo.generos());

        if (generoPrevio != null && vista.getComboGenero().getItems().contains(generoPrevio)) {
            vista.getComboGenero().setValue(generoPrevio);
        } else {
            vista.getComboGenero().setValue("Todos");
        }
    }

    // Fase 3 (E1 y E2): listeners de filtros en tiempo real
    private void registrarEventosFiltros() {
        vista.getCampoBusqueda().textProperty().addListener((obs, oldVal, newVal) -> actualizarLista());
        vista.getComboGenero().valueProperty().addListener((obs, oldVal, newVal) -> actualizarLista());
        vista.getGrupoDisponibilidad().selectedToggleProperty().addListener((obs, oldVal, newVal) -> actualizarLista());
    }

    // Fase 4 (E3, E4 y E5): selección en la lista y acciones sobre el libro
    private void registrarEventosSeleccionYAcciones() {
        vista.getListaLibros().getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionado) -> alSeleccionarLibro(seleccionado)
        );

        vista.getItemPrestar().setOnAction(e -> prestarSeleccionado());
        vista.getItemDevolver().setOnAction(e -> devolverSeleccionado());
        vista.getItemEliminar().setOnAction(e -> eliminarSeleccionado());
    }

    // E3: actualiza la ficha derecha y habilita/deshabilita Prestar, Devolver y Eliminar
    private void alSeleccionarLibro(Libro seleccionado) {
        vista.mostrarFicha(seleccionado);
        actualizarEstadoAcciones(seleccionado);
    }

    // Controla qué opciones de menú están activas según el libro seleccionado
    private void actualizarEstadoAcciones(Libro libro) {
        boolean haySeleccion = (libro != null);
        vista.getItemPrestar().setDisable(!haySeleccion || !libro.isDisponible());
        vista.getItemDevolver().setDisable(!haySeleccion || libro.isDisponible());
        vista.getItemEliminar().setDisable(!haySeleccion);
    }

    // E4: presta el libro seleccionado y refresca lista, ficha, menús y barra de estado
    private void prestarSeleccionado() {
        Libro libro = vista.getListaLibros().getSelectionModel().getSelectedItem();
        if (libro == null || !libro.prestar()) {
            return;
        }

        actualizarLista();
        vista.getListaLibros().refresh();

        // Si el filtro "Disponibles" estaba activo, el libro habrá salido de la lista y la selección será null
        Libro actual = vista.getListaLibros().getSelectionModel().getSelectedItem();
        vista.mostrarFicha(actual);
        actualizarEstadoAcciones(actual);
        vista.mostrarMensaje("Libro prestado: «" + libro.getTitulo() + "».");
    }

    // E4: devuelve el libro seleccionado y refresca lista, ficha, menús y barra de estado
    private void devolverSeleccionado() {
        Libro libro = vista.getListaLibros().getSelectionModel().getSelectedItem();
        if (libro == null || !libro.devolver()) {
            return;
        }

        actualizarLista();
        vista.getListaLibros().refresh();

        Libro actual = vista.getListaLibros().getSelectionModel().getSelectedItem();
        vista.mostrarFicha(actual);
        actualizarEstadoAcciones(actual);
        vista.mostrarMensaje("Libro devuelto: «" + libro.getTitulo() + "».");
    }

    // E5: pide confirmación antes de eliminar el libro del catálogo
    private void eliminarSeleccionado() {
        Libro libro = vista.getListaLibros().getSelectionModel().getSelectedItem();
        if (libro == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.initOwner(stage);
        confirmacion.setTitle("Eliminar libro");
        confirmacion.setHeaderText("¿Eliminar «" + libro.getTitulo() + "»?");
        confirmacion.setContentText("Esta acción quitará el libro del catálogo de la biblioteca.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            modelo.eliminar(libro);
            cargarGeneros();
            actualizarLista();
            vista.mostrarMensaje("Libro eliminado: «" + libro.getTitulo() + "».");
        }
    }

    // Aplica el predicado combinando filtros y actualiza el contador "Mostrando X de Y libros"
    private void actualizarLista() {
        filtrados.setPredicate(this::cumpleFiltros);
        vista.mostrarContador(filtrados.size(), modelo.getLibros().size());
    }

    // Comprueba si un libro pasa los tres filtros activos a la vez
    private boolean cumpleFiltros(Libro libro) {
        if (libro == null) {
            return false;
        }

        String texto = vista.getCampoBusqueda().getText();
        if (texto != null && !texto.trim().isEmpty()) {
            String filtro = texto.trim().toLowerCase();
            boolean coincideTitulo = libro.getTitulo().toLowerCase().contains(filtro);
            boolean coincideAutor = libro.getAutor().toLowerCase().contains(filtro);
            if (!coincideTitulo && !coincideAutor) {
                return false;
            }
        }

        String generoSeleccionado = vista.getComboGenero().getValue();
        if (generoSeleccionado != null && !"Todos".equals(generoSeleccionado)) {
            if (!generoSeleccionado.equalsIgnoreCase(libro.getGenero())) {
                return false;
            }
        }

        Toggle seleccionado = vista.getGrupoDisponibilidad().getSelectedToggle();
        if (seleccionado == vista.getRbDisponibles()) {
            return libro.isDisponible();
        }
        if (seleccionado == vista.getRbPrestados()) {
            return !libro.isDisponible();
        }

        return true;
    }
    
    private void alCerrarVentana(WindowEvent evento) {
    evento.consume();
    confirmarSalida();
}
    // Llamar a este método dentro del constructor de ControladorPrincipal:
private void registrarEventosGenerales() {
    vista.getItemNuevoLibro().setOnAction(e -> abrirDialogoNuevoLibro());
    vista.getItemSalir().setOnAction(e -> confirmarSalida());
    vista.getItemAcercaDe().setOnAction(e -> mostrarAcercaDe());

    // Al pulsar la X de la ventana: consumimos el cierre automático y llamamos al mismo método que Salir
        // X de la ventana
    stage.setOnCloseRequest(e -> alCerrarVentana(e));
}

// E6: abre el diálogo modal y recoge el resultado
private void abrirDialogoNuevoLibro() {
    VistaNuevoLibro dialogoVista = new VistaNuevoLibro(stage, modelo.generos());
    new ControladorNuevoLibro(modelo, dialogoVista);

    // El código se queda pausado aquí hasta que el usuario pulsa Guardar (válido) o Cancelar
    dialogoVista.mostrarYEsperar();

    Libro nuevo = dialogoVista.getLibroCreado();
    if (nuevo == null) {
        vista.mostrarMensaje("Alta cancelada.");
        return;
    }

    // Añadimos al modelo, refrescamos géneros por si escribió uno nuevo y seleccionamos el libro
    modelo.agregar(nuevo);
    cargarGeneros();
    actualizarLista();
    vista.getListaLibros().getSelectionModel().select(nuevo);
    vista.getListaLibros().scrollTo(nuevo);
    vista.mostrarMensaje("Añadido: «" + nuevo.getTitulo() + "».");
}

// E7: mismo método para Archivo -> Salir (Ctrl+Q) y para el botón X de la ventana
private void confirmarSalida() {
    ButtonType btnSalir = new ButtonType("Salir", ButtonBar.ButtonData.OK_DONE);
    Alert alerta = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Los datos no se guardan: al salir se perderán los libros añadidos y los préstamos realizados. ¿Quieres salir?",
            btnSalir,
            ButtonType.CANCEL
    );
    alerta.initOwner(stage);
    alerta.setTitle("Salir");
    alerta.setHeaderText(null);

    Optional<ButtonType> respuesta = alerta.showAndWait();
    if (respuesta.isPresent() && respuesta.get() == btnSalir) {
        // stage.close() cierra directamente sin volver a disparar setOnCloseRequest
        stage.close();
    }
}

// RI8: diálogo informativo para Ayuda -> Acerca de
private void mostrarAcercaDe() {
    Alert alerta = new Alert(Alert.AlertType.INFORMATION);
    alerta.initOwner(stage);
    alerta.setTitle("Acerca de");
    alerta.setHeaderText("Biblioteca — Desarrollo de Interfaces (2.º DAM)");
    alerta.setContentText("Aplicación de gestión de catálogo en memoria desarrollada con JavaFX y arquitectura MVC.");
    alerta.showAndWait();
}
}