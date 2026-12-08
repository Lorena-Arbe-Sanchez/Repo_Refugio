package org.egibide.gui.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.egibide.services.AdopcionService;
import org.egibide.services.AdoptanteService;
import org.egibide.services.AnimalService;
import org.egibide.services.RefugioService;
import org.egibide.models.Refugio;

public class InicioController {

    @FXML
    private Label lblNombreRefugio;

    @FXML
    private Label lblAnimales;

    @FXML
    private Label lblAdoptantes;

    @FXML
    private Label lblAdopciones;

    @FXML
    private Label lblRefugio;

    private final AnimalService animalService = new AnimalService();
    private final AdoptanteService adoptanteService = new AdoptanteService();
    private final AdopcionService adopcionService = new AdopcionService();
    private final RefugioService refugioService = new RefugioService();

    @FXML
    public void initialize() {
        cargarDatos();
    }

    @FXML
    public void cargarDatos() {
        try {
            long animales = animalService.listar().size();
            long adoptantes = adoptanteService.listar().size();
            long adopciones = adopcionService.listar().size();

            Refugio refugio = refugioService.buscar();

            lblAnimales.setText(String.valueOf(animales));
            lblAdoptantes.setText(String.valueOf(adoptantes));
            lblAdopciones.setText(String.valueOf(adopciones));

            lblRefugio.setText(refugio != null ? "1" : "0");

            lblNombreRefugio.setText(
                    refugio != null ? refugio.getNombre() : "Sin refugio configurado."
            );

        } catch (Exception e) {
            lblNombreRefugio.setText("Error al cargar los datos.");
            e.printStackTrace();
        }
    }
}