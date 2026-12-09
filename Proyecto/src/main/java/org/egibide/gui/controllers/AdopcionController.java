package org.egibide.gui.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.bson.types.ObjectId;
import org.egibide.models.Adopcion;
import org.egibide.services.AdopcionService;

import java.util.ArrayList;
import java.util.Optional;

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

    // Cargar adopciones
    private void cargarAdopciones() {
        tablaAdopciones.setItems(
                FXCollections.observableArrayList(adopcionService.listar())
        );
    }

    // Crear solicitud
    @FXML
    private void crearAdopcion() {
        mostrarFormulario(null);
    }

    // Modificar solicitud seleccionada
    @FXML
    private void modificarAdopcion() {
        Adopcion adopcion = tablaAdopciones.getSelectionModel().getSelectedItem();

        if (adopcion == null) {
            mostrarAviso("Selecciona una adopción para modificar.");
            return;
        }

        mostrarFormulario(adopcion);
    }

    // Formulario común para crear y modificar
    private void mostrarFormulario(Adopcion adopcionOriginal) {

        boolean esNueva = adopcionOriginal == null;

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle(esNueva ? "Nueva solicitud" : "Modificar solicitud");
        dialogo.setHeaderText(esNueva
                ? "Introduce los datos de la solicitud."
                : "Modifica las observaciones.");

        ButtonType botonGuardar = new ButtonType(
                "Guardar", ButtonBar.ButtonData.OK_DONE
        );

        dialogo.getDialogPane().getButtonTypes().addAll(
                botonGuardar, ButtonType.CANCEL
        );

        TextField txtAnimalId = new TextField();
        TextField txtDniAdoptante = new TextField();
        TextArea txtObservaciones = new TextArea();

        txtObservaciones.setPrefRowCount(3);

        if (!esNueva) {
            txtAnimalId.setText(adopcionOriginal.getAnimalId().toHexString());
            txtDniAdoptante.setText(adopcionOriginal.getDniAdoptante());

            txtAnimalId.setDisable(true);
            txtDniAdoptante.setDisable(true);

            txtObservaciones.setText(adopcionOriginal.getObservaciones());
        }

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);

        // TODO : El id y el dni deberian de segir por unos ComboBox (para no tener q teclear; solo clicar en la opcion deseada)
        if (esNueva) {
            formulario.addRow(0, new Label("ID del animal:"), txtAnimalId);
            formulario.addRow(1, new Label("DNI del adoptante:"), txtDniAdoptante);
            formulario.addRow(2, new Label("Observaciones:"), txtObservaciones);
        } else {
            formulario.addRow(0, new Label("ID del animal:"), txtAnimalId);
            formulario.addRow(1, new Label("DNI del adoptante:"), txtDniAdoptante);
            formulario.addRow(2, new Label("Observaciones:"), txtObservaciones);
        }

        dialogo.getDialogPane().setContent(formulario);

        Optional<ButtonType> resultado = dialogo.showAndWait();

        if (resultado.isPresent() && resultado.get() == botonGuardar) {
            try {
                Adopcion adopcion = new Adopcion();

                if (esNueva) {
                    String idTexto = txtAnimalId.getText().trim();

                    if (!ObjectId.isValid(idTexto)) {
                        throw new IllegalArgumentException(
                                "El ID del animal no tiene un formato válido."
                        );
                    }

                    adopcion.setAnimalId(new ObjectId(idTexto));
                    adopcion.setDniAdoptante(txtDniAdoptante.getText().trim());
                    adopcion.setObservaciones(txtObservaciones.getText().trim());
                    adopcion.setSeguimiento(new ArrayList<>());

                    adopcionService.crear(adopcion);

                    mostrarInformacion("Solicitud creada correctamente.");

                } else {
                    adopcion.setId(adopcionOriginal.getId());
                    adopcion.setObservaciones(txtObservaciones.getText().trim());
                    adopcion.setSeguimiento(adopcionOriginal.getSeguimiento());

                    boolean correcto = adopcionService.actualizar(adopcion);

                    if (correcto) {
                        mostrarInformacion("Solicitud modificada correctamente.");
                    } else {
                        mostrarAviso("No se ha podido modificar la solicitud.");
                    }
                }

                cargarAdopciones();

            } catch (Exception e) {
                mostrarError(e.getMessage());
            }
        }
    }

    // Aprobar solicitud seleccionada
    @FXML
    private void aprobarAdopcion() {
        Adopcion adopcion = obtenerSeleccionada();

        if (adopcion == null) {
            return;
        }

        try {
            boolean correcto = adopcionService.aprobar(adopcion.getId());

            if (correcto) {
                mostrarInformacion("Solicitud aprobada correctamente.");
                cargarAdopciones();
            } else {
                mostrarAviso("No se ha podido aprobar la solicitud.");
            }

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // Rechazar solicitud seleccionada
    @FXML
    private void rechazarAdopcion() {
        Adopcion adopcion = obtenerSeleccionada();

        if (adopcion == null) {
            return;
        }

        try {
            boolean correcto = adopcionService.rechazar(adopcion.getId());

            if (correcto) {
                mostrarInformacion("Solicitud rechazada correctamente.");
                cargarAdopciones();
            } else {
                mostrarAviso("No se ha podido rechazar la solicitud.");
            }

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // Dar de baja solicitud seleccionada
    @FXML
    private void darDeBaja() {
        Adopcion adopcion = obtenerSeleccionada();

        if (adopcion == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Dar de baja solicitud.");
        confirmacion.setHeaderText("¿Quieres dar de baja esta solicitud?");
        confirmacion.setContentText(
                "Solicitud: " + adopcion.getId()
        );

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean correcto = adopcionService.darDeBaja(adopcion.getId());

                if (correcto) {
                    mostrarInformacion("Solicitud dada de baja correctamente.");
                    cargarAdopciones();
                } else {
                    mostrarAviso("No se ha podido dar de baja la solicitud.");
                }

            } catch (Exception e) {
                mostrarError(e.getMessage());
            }
        }
    }

    // Obtener adopción seleccionada
    private Adopcion obtenerSeleccionada() {
        Adopcion adopcion = tablaAdopciones.getSelectionModel().getSelectedItem();

        if (adopcion == null) {
            mostrarAviso("Selecciona una adopción.");
        }

        return adopcion;
    }

    private void mostrarAviso(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInformacion(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Información");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText("No se ha podido realizar la operación.");
        alerta.setContentText(
                mensaje != null ? mensaje : "Se ha producido un error inesperado."
        );
        alerta.showAndWait();
    }
}