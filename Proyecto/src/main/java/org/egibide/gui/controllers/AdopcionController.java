package org.egibide.gui.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.egibide.models.Adopcion;
import org.egibide.services.AdopcionService;

public class AdopcionController {

    @FXML
    private TableView<Adopcion> tablaAdopciones;

    @FXML
    private TableColumn<Adopcion, Object> colId;
    @FXML
    private TableColumn<Adopcion, Object> colAnimalId;
    @FXML
    private TableColumn<Adopcion, String> colDniAdoptante;
    @FXML
    private TableColumn<Adopcion, String> colEstado;
    @FXML
    private TableColumn<Adopcion, Object> colFechaSolicitud;
    @FXML
    private TableColumn<Adopcion, Object> colFechaResolucion;

    private final AdopcionService adopcionService = new AdopcionService();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAnimalId.setCellValueFactory(new PropertyValueFactory<>("animalId"));
        colDniAdoptante.setCellValueFactory(new PropertyValueFactory<>("dniAdoptante"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colFechaSolicitud.setCellValueFactory(new PropertyValueFactory<>("fechaSolicitud"));
        colFechaResolucion.setCellValueFactory(new PropertyValueFactory<>("fechaResolucion"));

        cargarAdopciones();
    }

    private void cargarAdopciones() {
        tablaAdopciones.setItems(
                FXCollections.observableArrayList(adopcionService.listar())
        );
    }
}