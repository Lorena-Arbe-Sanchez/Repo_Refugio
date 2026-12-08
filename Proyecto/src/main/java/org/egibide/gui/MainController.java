package org.egibide.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {

    @FXML
    private BorderPane mainPane;

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize() {
        mostrarInicio();
    }

    @FXML
    private void mostrarInicio() {
        cargarVista("inicio.fxml");
    }

    @FXML
    private void mostrarAnimales() {
        cargarVista("animales.fxml");
    }

    @FXML
    private void mostrarAdoptantes() {
        cargarVista("adoptantes.fxml");
    }

    @FXML
    private void mostrarAdopciones() {
        cargarVista("adopciones.fxml");
    }

    @FXML
    private void mostrarRefugio() {
        cargarVista("refugio.fxml");
    }

    @FXML
    private void mostrarUtilidades() {
        cargarVista("utils.fxml");
    }

    private void cargarVista(String nombreVista) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/gui/views/" + nombreVista)
            );

            Parent vista = loader.load();
            contentArea.getChildren().setAll(vista);

        } catch (IOException e) {
            mostrarError("No se ha podido cargar la pantalla: " + nombreVista);
            e.printStackTrace();
        }
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText("Error al cargar la pantalla");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}