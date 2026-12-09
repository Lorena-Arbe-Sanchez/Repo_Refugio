package org.egibide.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.egibide.utils.DatabaseConnection;

public class MainFX extends Application {

    private DatabaseConnection conexion;

    @Override
    public void start(Stage stage) {
        try {
            conexion = DatabaseConnection.getInstance();

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/gui/main.fxml")
            );

            Scene scene = new Scene(loader.load(), 1200, 750);
            scene.getStylesheets().add(
                    getClass().getResource("/gui/styles.css").toExternalForm()
            );

            // TODO : Habría q pillar el nombre de la BD, por si se ha cambiado
            stage.setTitle("Refugio Huellas Felices");
            stage.setMinWidth(1000);
            stage.setMinHeight(650);
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            detenerAplicacion();
        }
    }

    @Override
    public void stop() {
        detenerAplicacion();
    }

    private void detenerAplicacion() {
        if (conexion != null) {
            conexion.close();
            conexion = null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}