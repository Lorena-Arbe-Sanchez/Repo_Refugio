package org.egibide.gui.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.egibide.models.Adoptante;
import org.egibide.services.AdoptanteService;

public class AdoptanteController {

    @FXML
    private TableView<Adoptante> tablaAdoptantes;

    @FXML
    private TableColumn<Adoptante, String> colDni;
    @FXML
    private TableColumn<Adoptante, String> colNombre;
    @FXML
    private TableColumn<Adoptante, String> colApellido1;
    @FXML
    private TableColumn<Adoptante, String> colApellido2;
    @FXML
    private TableColumn<Adoptante, String> colTelefono;
    @FXML
    private TableColumn<Adoptante, String> colEmail;

    private final AdoptanteService adoptanteService = new AdoptanteService();

    @FXML
    public void initialize() {
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido1.setCellValueFactory(new PropertyValueFactory<>("apellido1"));
        colApellido2.setCellValueFactory(new PropertyValueFactory<>("apellido2"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        cargarAdoptantes();
    }

    private void cargarAdoptantes() {
        tablaAdoptantes.setItems(
                FXCollections.observableArrayList(adoptanteService.listar())
        );
    }
}