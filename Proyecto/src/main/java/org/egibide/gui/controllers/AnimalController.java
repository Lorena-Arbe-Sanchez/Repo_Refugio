package org.egibide.gui.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.egibide.models.Animal;
import org.egibide.services.AnimalService;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Optional;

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

    @FXML
    private TextField txtBuscar;

    private final AnimalService animalService = new AnimalService();

    private final ObservableList<Animal> listaAnimales =
            FXCollections.observableArrayList();

    private FilteredList<Animal> animalesFiltrados;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEspecie.setCellValueFactory(new PropertyValueFactory<>("especie"));
        colRaza.setCellValueFactory(new PropertyValueFactory<>("raza"));
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));
        colSexo.setCellValueFactory(new PropertyValueFactory<>("sexo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        animalesFiltrados = new FilteredList<>(listaAnimales, animal -> true);
        tablaAnimales.setItems(animalesFiltrados);

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) ->
                filtrarAnimales(nuevo)
        );

        cargarAnimales();
    }

    private void cargarAnimales() {
        listaAnimales.setAll(animalService.listar());
    }

    // Crear animal
    @FXML
    private void crearAnimal() {
        mostrarFormulario(null);
    }

    // Modificar animal seleccionado
    @FXML
    private void modificarAnimal() {
        Animal animal = tablaAnimales.getSelectionModel().getSelectedItem();

        if (animal == null) {
            mostrarAviso("Selecciona un animal de la tabla.");
            return;
        }

        mostrarFormulario(animal);
    }

    // Formulario común para crear y modificar
    private void mostrarFormulario(Animal animalOriginal) {
        boolean esNuevo = animalOriginal == null;

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle(esNuevo ? "Añadir animal" : "Modificar animal");
        dialogo.setHeaderText(esNuevo
                ? "Introduce los datos del nuevo animal."
                : "Modifica los datos del animal.");

        ButtonType botonGuardar = new ButtonType(
                "Guardar", ButtonBar.ButtonData.OK_DONE
        );

        dialogo.getDialogPane().getButtonTypes().addAll(
                botonGuardar, ButtonType.CANCEL
        );

        TextField txtNombre = new TextField();
        TextField txtEspecie = new TextField();
        TextField txtRaza = new TextField();
        TextField txtEdad = new TextField();

        ComboBox<String> cmbSexo = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Macho", "Hembra", "Desconocido"
                )
        );

        TextArea txtDescripcion = new TextArea();
        txtDescripcion.setPrefRowCount(3);

        DatePicker fechaIngreso = new DatePicker();

        if (!esNuevo) {
            txtNombre.setText(animalOriginal.getNombre());
            txtEspecie.setText(animalOriginal.getEspecie());
            txtRaza.setText(animalOriginal.getRaza());

            txtEdad.setText(
                    animalOriginal.getEdad() != null
                            ? animalOriginal.getEdad().toString()
                            : ""
            );

            cmbSexo.setValue(animalOriginal.getSexo());
            txtDescripcion.setText(animalOriginal.getDescripcion());

            if (animalOriginal.getFechaIngreso() != null) {
                fechaIngreso.setValue(
                        animalOriginal.getFechaIngreso().toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                );
            }
        } else {
            cmbSexo.setValue("Desconocido");
            fechaIngreso.setValue(LocalDate.now());
        }

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);

        formulario.addRow(0, new Label("Nombre:"), txtNombre);
        formulario.addRow(1, new Label("Especie:"), txtEspecie);
        formulario.addRow(2, new Label("Raza:"), txtRaza);
        formulario.addRow(3, new Label("Edad:"), txtEdad);
        formulario.addRow(4, new Label("Sexo:"), cmbSexo);
        formulario.addRow(5, new Label("Descripción:"), txtDescripcion);
        formulario.addRow(6, new Label("Fecha de ingreso:"), fechaIngreso);

        dialogo.getDialogPane().setContent(formulario);

        Optional<ButtonType> resultado = dialogo.showAndWait();

        if (resultado.isPresent() && resultado.get() == botonGuardar) {
            try {
                Integer edad = txtEdad.getText().isBlank()
                        ? null
                        : Integer.valueOf(txtEdad.getText().trim());

                Animal animal = new Animal();

                if (!esNuevo) {
                    animal.setId(animalOriginal.getId());
                    animal.setEstado(animalOriginal.getEstado());
                    animal.setHistorialMedico(
                            animalOriginal.getHistorialMedico()
                    );
                    animal.setEliminado(animalOriginal.getEliminado());
                } else {
                    animal.setHistorialMedico(new ArrayList<>());
                    animal.setEliminado(false);
                }

                animal.setNombre(txtNombre.getText().trim());
                animal.setEspecie(txtEspecie.getText().trim());
                animal.setRaza(txtRaza.getText().trim());
                animal.setEdad(edad);
                animal.setSexo(cmbSexo.getValue());
                animal.setDescripcion(txtDescripcion.getText().trim());

                if (fechaIngreso.getValue() != null) {
                    Date fecha = Date.from(
                            fechaIngreso.getValue()
                                    .atStartOfDay(ZoneId.systemDefault())
                                    .toInstant()
                    );

                    animal.setFechaIngreso(fecha);
                }

                if (esNuevo) {
                    animalService.crear(animal);
                    mostrarInformacion("Animal creado correctamente.");
                } else {
                    boolean correcto = animalService.actualizar(animal);

                    if (correcto) {
                        mostrarInformacion("Animal modificado correctamente.");
                    } else {
                        mostrarAviso("No se ha podido modificar el animal.");
                    }
                }

                cargarAnimales();

            } catch (NumberFormatException e) {
                mostrarError("La edad debe ser un número entero.");
            } catch (Exception e) {
                mostrarError(e.getMessage());
            }
        }
    }

    // Dar de baja animal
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
        alerta.setContentText(
                "Esta operación no se puede realizar si tiene una adopción aprobada."
        );

        Optional<ButtonType> resultado = alerta.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean correcto = animalService.darDeBaja(animal.getId());

                if (correcto) {
                    mostrarInformacion("Animal dado de baja correctamente.");
                    cargarAnimales();
                } else {
                    mostrarAviso("No se ha podido dar de baja al animal.");
                }

            } catch (Exception e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void filtrarAnimales(String texto) {
        String busqueda = texto.trim().toLowerCase(Locale.ROOT);

        animalesFiltrados.setPredicate(animal -> {
            if (busqueda.isEmpty()) {
                return true;
            }

            return contiene(animal.getId(), busqueda)
                    || contiene(animal.getNombre(), busqueda)
                    || contiene(animal.getEspecie(), busqueda)
                    || contiene(animal.getRaza(), busqueda)
                    || contiene(animal.getEdad(), busqueda)
                    || contiene(animal.getSexo(), busqueda)
                    || contiene(animal.getDescripcion(), busqueda)
                    || contiene(animal.getEstado(), busqueda)
                    || contiene(animal.getFechaIngreso(), busqueda);
        });
    }

    private boolean contiene(Object valor, String busqueda) {
        return valor != null
                && valor.toString().toLowerCase(Locale.ROOT).contains(busqueda);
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