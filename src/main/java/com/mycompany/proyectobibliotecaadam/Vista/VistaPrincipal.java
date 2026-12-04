package com.mycompany.proyectobibliotecaadam.Vista;

import com.mycompany.proyectobibliotecaadam.Modelo.Libro;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** Vista principal de la aplicación de biblioteca organizada en cinco zonas. */
public class VistaPrincipal {

    private final BorderPane raiz = new BorderPane();

    // Menú superior
    private MenuItem itemNuevoLibro;
    private MenuItem itemSalir;
    private MenuItem itemPrestar;
    private MenuItem itemDevolver;
    private MenuItem itemAcercaDe;

    // Zona izquierda: filtros
    private TextField campoBusqueda;
    private ComboBox<String> comboGenero;
    private ToggleGroup grupoDisponibilidad;
    private RadioButton rbTodos;
    private RadioButton rbDisponibles;
    private RadioButton rbPrestados;

    // Zona central: lista y contador
    private ListView<Libro> listaLibros;
    private MenuItem itemEliminar;
    private Label etiquetaContador;

    // Zona derecha: ficha del libro
    private VBox panelFicha;
    private GridPane gridFicha;
    private Label lblSinSeleccion;
    private Label lblTituloValor;
    private Label lblAutorValor;
    private Label lblAnioValor;
    private Label lblPaginasValor;
    private Label lblGeneroValor;
    private Label lblEstadoValor;

    // Zona inferior: barra de estado
    private Label barraEstado;

    /** Construye la ventana principal con sus cinco zonas. */
    public VistaPrincipal() {
        raiz.setTop(crearMenu());
        raiz.setLeft(crearFiltros());
        raiz.setCenter(crearLista());
        raiz.setRight(crearFicha());
        raiz.setBottom(crearBarraEstado());
        mostrarFicha(null);
        mostrarMensaje("Listo.");
    }

    /**
     * Devuelve el contenedor raíz de la vista principal.
     * @return panel BorderPane raíz
     */
    public BorderPane getRaiz() {
        return raiz;
    }

    private MenuBar crearMenu() {
        Menu menuArchivo = new Menu("Archivo");
        itemNuevoLibro = new MenuItem("Nuevo libro…");
        itemNuevoLibro.setAccelerator(KeyCombination.keyCombination("Shortcut+N"));
        itemSalir = new MenuItem("Salir");
        itemSalir.setAccelerator(KeyCombination.keyCombination("Shortcut+Q"));
        menuArchivo.getItems().addAll(itemNuevoLibro, new SeparatorMenuItem(), itemSalir);

        Menu menuLibro = new Menu("Libro");
        itemPrestar = new MenuItem("Prestar");
        itemDevolver = new MenuItem("Devolver");
        menuLibro.getItems().addAll(itemPrestar, itemDevolver);

        Menu menuAyuda = new Menu("Ayuda");
        itemAcercaDe = new MenuItem("Acerca de");
        menuAyuda.getItems().add(itemAcercaDe);

        return new MenuBar(menuArchivo, menuLibro, menuAyuda);
    }

    private VBox crearFiltros() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(12));
        panel.setPrefWidth(210);

        Label lblBuscar = new Label("Buscar");
        lblBuscar.setFont(Font.font("System", FontWeight.BOLD, 13));

        campoBusqueda = new TextField();
        campoBusqueda.setPromptText("Título o autor");

        Label lblGenero = new Label("Género");
        lblGenero.setFont(Font.font("System", FontWeight.BOLD, 13));

        comboGenero = new ComboBox<>();
        comboGenero.setMaxWidth(Double.MAX_VALUE);

        Label lblEstado = new Label("Disponibilidad");
        lblEstado.setFont(Font.font("System", FontWeight.BOLD, 13));

        grupoDisponibilidad = new ToggleGroup();
        rbTodos = new RadioButton("Todos");
        rbDisponibles = new RadioButton("Disponibles");
        rbPrestados = new RadioButton("Prestados");
        rbTodos.setToggleGroup(grupoDisponibilidad);
        rbDisponibles.setToggleGroup(grupoDisponibilidad);
        rbPrestados.setToggleGroup(grupoDisponibilidad);
        rbTodos.setSelected(true);

        panel.getChildren().addAll(
                lblBuscar,
                campoBusqueda,
                lblGenero,
                comboGenero,
                lblEstado,
                rbTodos,
                rbDisponibles,
                rbPrestados
        );
        return panel;
    }

    private VBox crearLista() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(12));

        listaLibros = new ListView<>();
        VBox.setVgrow(listaLibros, Priority.ALWAYS);

        ContextMenu menuContextual = new ContextMenu();
        itemEliminar = new MenuItem("Eliminar");
        menuContextual.getItems().add(itemEliminar);
        listaLibros.setContextMenu(menuContextual);

        etiquetaContador = new Label("Mostrando 0 de 0 libros");

        panel.getChildren().addAll(listaLibros, etiquetaContador);
        return panel;
    }

    private VBox crearFicha() {
        panelFicha = new VBox(12);
        panelFicha.setPadding(new Insets(12));
        panelFicha.setPrefWidth(260);

        Label cabecera = new Label("Ficha");
        cabecera.setFont(Font.font("System", FontWeight.BOLD, 14));

        lblSinSeleccion = new Label("Selecciona un libro");

        gridFicha = new GridPane();
        gridFicha.setHgap(8);
        gridFicha.setVgap(8);

        lblTituloValor = new Label();
        lblAutorValor = new Label();
        lblAnioValor = new Label();
        lblPaginasValor = new Label();
        lblGeneroValor = new Label();
        lblEstadoValor = new Label();
        lblEstadoValor.setFont(Font.font("System", FontWeight.BOLD, 12));

        gridFicha.add(new Label("Título:"), 0, 0);
        gridFicha.add(lblTituloValor, 1, 0);
        gridFicha.add(new Label("Autor:"), 0, 1);
        gridFicha.add(lblAutorValor, 1, 1);
        gridFicha.add(new Label("Año:"), 0, 2);
        gridFicha.add(lblAnioValor, 1, 2);
        gridFicha.add(new Label("Páginas:"), 0, 3);
        gridFicha.add(lblPaginasValor, 1, 3);
        gridFicha.add(new Label("Género:"), 0, 4);
        gridFicha.add(lblGeneroValor, 1, 4);
        gridFicha.add(new Label("Estado:"), 0, 5);
        gridFicha.add(lblEstadoValor, 1, 5);

        Label ayudaAcciones = new Label( "Prestar y Devolver están en el menú Libro. "+ "Para eliminar un libro, haz clic derecho sobre él en la lista.");
        ayudaAcciones.setWrapText(true);

        panelFicha.getChildren().addAll(cabecera, lblSinSeleccion, gridFicha, ayudaAcciones);
        return panelFicha;
    }

    private VBox crearBarraEstado() {
        VBox panel = new VBox();
        panel.setPadding(new Insets(6, 12, 6, 12));
        barraEstado = new Label();
        panel.getChildren().add(barraEstado);
        return panel;
    }

    /**
     * Muestra los datos del libro seleccionado o el aviso sin selección.
     * @param libro libro seleccionado o null
     */
    public void mostrarFicha(Libro libro) {
        boolean hayLibro = (libro != null);
        lblSinSeleccion.setVisible(!hayLibro);
        lblSinSeleccion.setManaged(!hayLibro);
        gridFicha.setVisible(hayLibro);
        gridFicha.setManaged(hayLibro);

        if (!hayLibro) {
            return;
        }

        lblTituloValor.setText(libro.getTitulo());
        lblAutorValor.setText(libro.getAutor());
        lblAnioValor.setText(String.valueOf(libro.getAnio()));
        lblPaginasValor.setText(String.valueOf(libro.getPaginas()));
        lblGeneroValor.setText(libro.getGenero());
        if (libro.isDisponible()) {
            lblEstadoValor.setText("Disponible");
            lblEstadoValor.setTextFill(Color.GREEN);
        } else {
            lblEstadoValor.setText("Prestado");
            lblEstadoValor.setTextFill(Color.RED);
        }
    }

    /**
     * Actualiza el mensaje de la barra de estado inferior.
     * @param texto mensaje a mostrar
     */
    public void mostrarMensaje(String texto) {
        barraEstado.setText(texto);
    }

    /**
     * Actualiza el contador de libros mostrados frente al total.
     * @param visibles libros visibles tras filtrar
     * @param total total de libros en el catálogo
     */
    public void mostrarContador(int visibles, int total) {
        etiquetaContador.setText("Mostrando " + visibles + " de " + total + " libros");
    }

    /** @return opción de menú Nuevo libro */
public MenuItem getItemNuevoLibro() { return itemNuevoLibro; }

/** @return opción de menú Salir */
public MenuItem getItemSalir() { return itemSalir; }

/** @return opción de menú Prestar */
public MenuItem getItemPrestar() { return itemPrestar; }

/** @return opción de menú Devolver */
public MenuItem getItemDevolver() { return itemDevolver; }

/** @return opción de menú Acerca de */
public MenuItem getItemAcercaDe() { return itemAcercaDe; }

/** @return opción Eliminar del menú contextual */
public MenuItem getItemEliminar() { return itemEliminar; }

/** @return campo de búsqueda por título o autor */
public TextField getCampoBusqueda() { return campoBusqueda; }

/** @return desplegable de género */
public ComboBox<String> getComboGenero() { return comboGenero; }

/** @return grupo de los botones de disponibilidad */
public ToggleGroup getGrupoDisponibilidad() { return grupoDisponibilidad; }

/** @return botón de radio Todos */
public RadioButton getRbTodos() { return rbTodos; }

/** @return botón de radio Disponibles */
public RadioButton getRbDisponibles() { return rbDisponibles; }

/** @return botón de radio Prestados */
public RadioButton getRbPrestados() { return rbPrestados; }

/** @return lista de libros */
public ListView<Libro> getListaLibros() { return listaLibros; }
}
