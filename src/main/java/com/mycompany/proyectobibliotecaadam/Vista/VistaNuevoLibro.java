package com.mycompany.proyectobibliotecaadam.Vista;

import com.mycompany.proyectobibliotecaadam.Modelo.Libro;
import java.time.Year;
import java.util.Collection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Ventana modal para dar de alta un nuevo libro en el catálogo. */
public class VistaNuevoLibro {

    private final Stage dialogStage;
    private final TextField txtTitulo;
    private final TextField txtAutor;
    private final Spinner<Integer> spnAnio;
    private final Spinner<Integer> spnPaginas;
    private final ComboBox<String> cmbGenero;
    private final Button btnGuardar;
    private final Button btnCancelar;

    // Aquí guardamos el libro resultante para que ControladorPrincipal lo recoja al cerrarse el diálogo (Regla A5)
    private Libro libroCreado;

    /**
     * Construye el diálogo modal de nuevo libro asociado a una ventana propietaria.
     * @param owner ventana principal propietaria
     * @param generosExistentes géneros disponibles para sugerir en el desplegable
     */
    public VistaNuevoLibro(Stage owner, Collection<String> generosExistentes) {
        dialogStage = new Stage();
        // WINDOW_MODAL + initOwner: bloquea la ventana principal hasta cerrar este diálogo
        dialogStage.initModality(Modality.WINDOW_MODAL);
        dialogStage.initOwner(owner);
        dialogStage.setTitle("Nuevo libro");
        dialogStage.setResizable(false);

        txtTitulo = new TextField();
        txtTitulo.setPromptText("Título del libro");

        txtAutor = new TextField();
        txtAutor.setPromptText("Autor del libro");

        // Spinner numérico limitado como máximo al año actual (como pide el vídeo y el enunciado)
        int anioActual = Year.now().getValue();
        spnAnio = new Spinner<>();
        spnAnio.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, anioActual, anioActual));
        spnAnio.setEditable(true);

        spnPaginas = new Spinner<>();
        spnPaginas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5000, 200));
        spnPaginas.setEditable(true);

        // ComboBox editable: permite elegir un género existente o escribir uno nuevo
        cmbGenero = new ComboBox<>();
        cmbGenero.setEditable(true);
        cmbGenero.setPromptText("Selecciona o escribe un género");
        if (generosExistentes != null) {
            cmbGenero.getItems().addAll(generosExistentes);
        }

        // DefaultButton = se activa con Enter; CancelButton = se activa con Escape (Requisito RI7)
        btnGuardar = new Button("Guardar");
        btnGuardar.setDefaultButton(true);

        btnCancelar = new Button("Cancelar");
        btnCancelar.setCancelButton(true);

        GridPane formulario = crearFormulario();
        HBox botones = new HBox(10, btnCancelar, btnGuardar);
        botones.setAlignment(Pos.CENTER_RIGHT);

        VBox raiz = new VBox(15, formulario, botones);
        raiz.setPadding(new Insets(16));

        dialogStage.setScene(new Scene(raiz));
    }

    private GridPane crearFormulario() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Título:"), 0, 0);
        grid.add(txtTitulo, 1, 0);
        grid.add(new Label("Autor:"), 0, 1);
        grid.add(txtAutor, 1, 1);
        grid.add(new Label("Año:"), 0, 2);
        grid.add(spnAnio, 1, 2);
        grid.add(new Label("Páginas:"), 0, 3);
        grid.add(spnPaginas, 1, 3);
        grid.add(new Label("Género:"), 0, 4);
        grid.add(cmbGenero, 1, 4);

        return grid;
    }

    /** Muestra el diálogo modal y detiene la ejecución hasta que se cierre. */
    public void mostrarYEsperar() {
        dialogStage.showAndWait();
    }

    /** Cierra la ventana modal. */
    public void cerrar() {
        dialogStage.close();
    }

    /**
     * Guarda el libro creado cuando la validación es correcta.
     * @param libroCreado libro válido o null si se canceló
     */
    public void setLibroCreado(Libro libroCreado) {
        this.libroCreado = libroCreado;
    }

    /**
     * Devuelve el libro creado tras cerrarse el diálogo.
     * @return el nuevo libro o null si el usuario canceló
     */
    public Libro getLibroCreado() {
        return libroCreado;
    }

    /** @return ventana modal del diálogo */
public Stage getDialogStage() { return dialogStage; }

/** @return campo del título */
public TextField getTxtTitulo() { return txtTitulo; }

/** @return campo del autor */
public TextField getTxtAutor() { return txtAutor; }

/** @return selector del año */
public Spinner<Integer> getSpnAnio() { return spnAnio; }

/** @return selector de páginas */
public Spinner<Integer> getSpnPaginas() { return spnPaginas; }

/** @return desplegable editable de género */
public ComboBox<String> getCmbGenero() { return cmbGenero; }

/** @return botón Guardar */
public Button getBtnGuardar() { return btnGuardar; }

/** @return botón Cancelar */
public Button getBtnCancelar() { return btnCancelar; }
}