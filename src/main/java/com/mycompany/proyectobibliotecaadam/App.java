package com.mycompany.proyectobibliotecaadam;
import com.mycompany.proyectobibliotecaadam.Controlador.ControladorPrincipal;
import com.mycompany.proyectobibliotecaadam.Modelo.Biblioteca;
import com.mycompany.proyectobibliotecaadam.Vista.VistaPrincipal;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
/**
 * JavaFX App
 */
public class App extends Application {
    @Override
public void start(Stage stage) {
    Biblioteca modelo = Biblioteca.conDatosDeEjemplo();
    VistaPrincipal vista = new VistaPrincipal();
    new ControladorPrincipal(modelo, vista, stage); // lo activamos en la Fase 3

    stage.setTitle("Biblioteca");
    stage.setScene(new Scene(vista.getRaiz(), 900, 550));
    stage.setMinWidth(750);
    stage.setMinHeight(450);
    stage.show();
}
    public static void main(String[] args) {
        launch();
    }
}