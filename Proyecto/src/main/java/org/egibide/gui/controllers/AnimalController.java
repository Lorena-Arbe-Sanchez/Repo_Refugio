package org.egibide.gui.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.egibide.models.Animal;
import org.egibide.services.AnimalService;

import java.util.Optional;

/* TODO
El botón de actualizar en todos lados no seria necesario,
ya q al clicar en cada apartado ya se deberían de actualizar
los datos, y además después de las operaciones CRUD si algo
se ha cambiado debería de aparecer automáticamente.
 */

public class AnimalController {

    @FXML
    private TableView<Animal> tablaAnimales;

    @FXML
    private TableColumn<Animal, Object> colId;
    @FXML
    private TableColumn<Animal, String> colNombre;
    @FXML
    private TableColumn<Animal, String> colEspecie;
    @FXML
    private TableColumn<Animal, String> colRaza;
    @FXML
    private TableColumn<Animal, Integer> colEdad;
    @FXML
    private TableColumn<Animal, String> colSexo;
    @FXML
    private TableColumn<Animal, String> colEstado;

    private final AnimalService animalService = new AnimalService();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEspecie.setCellValueFactory(new PropertyValueFactory<>("especie"));
        colRaza.setCellValueFactory(new PropertyValueFactory<>("raza"));
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));
        colSexo.setCellValueFactory(new PropertyValueFactory<>("sexo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        cargarAnimales();
    }

    @FXML
    public void cargarAnimales() {
        tablaAnimales.setItems(
                FXCollections.observableArrayList(animalService.listar())
        );
    }

    /*@FXML
    private void crearAnimal() {
        try {
            // Código para crear el animal

            animalService.crear(animal);

            mostrarInformacion("Animal creado correctamente");
            cargarAnimales();

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }*/

    @FXML
    private void darDeBaja() {
        Animal animal = tablaAnimales.getSelectionModel().getSelectedItem();

        if (animal == null) {
            mostrarAviso("Selecciona un animal de la tabla.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Dar de baja");
        alerta.setHeaderText("¿Dar de baja a " + animal.getNombre() + "?");
        alerta.setContentText("Esta operación no se puede realizar si tiene una adopción aprobada.");

        Optional<ButtonType> resultado = alerta.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            boolean correcto = animalService.darDeBaja(animal.getId());

            if (correcto) {
                mostrarInformacion("Animal dado de baja correctamente.");
                cargarAnimales();
            } else {
                mostrarAviso("No se ha podido dar de baja al animal.");
            }
        }
    }

    private void mostrarAviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }

    private void mostrarInformacion(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}