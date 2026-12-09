package org.egibide.gui.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;
import org.egibide.models.Adopcion;
import org.egibide.models.Adoptante;
import org.egibide.models.Animal;
import org.egibide.services.AdopcionService;
import org.egibide.services.AdoptanteService;
import org.egibide.services.AnimalService;

import java.util.ArrayList;
import java.util.Locale;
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

    @FXML
    private TextField txtBuscar;

    private final AdopcionService adopcionService = new AdopcionService();
    private final AnimalService animalService = new AnimalService();
    private final AdoptanteService adoptanteService = new AdoptanteService();

    private final ObservableList<Adopcion> listaAdopciones =
            FXCollections.observableArrayList();

    private FilteredList<Adopcion> adopcionesFiltradas;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAnimalId.setCellValueFactory(new PropertyValueFactory<>("animalId"));
        colDniAdoptante.setCellValueFactory(new PropertyValueFactory<>("dniAdoptante"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colFechaSolicitud.setCellValueFactory(new PropertyValueFactory<>("fechaSolicitud"));
        colFechaResolucion.setCellValueFactory(new PropertyValueFactory<>("fechaResolucion"));

        adopcionesFiltradas = new FilteredList<>(listaAdopciones, adopcion -> true);
        tablaAdopciones.setItems(adopcionesFiltradas);

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) ->
                filtrarAdopciones(nuevo)
        );

        cargarAdopciones();
    }

    private void cargarAdopciones() {
        listaAdopciones.setAll(adopcionService.listar());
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

        ComboBox<Animal> cmbAnimal = new ComboBox<>();
        ComboBox<Adoptante> cmbAdoptante = new ComboBox<>();

        // Filtrar los animales del ComboBox para que solo permita crear solicitudes para animales disponibles o reservados
        cmbAnimal.setItems(
                FXCollections.observableArrayList(
                        animalService.listar().stream()
                                .filter(a -> a.getEstado().equals("disponible")
                                        || a.getEstado().equals("reservado"))
                                .toList()
                )
        );

        cmbAdoptante.setItems(
                FXCollections.observableArrayList(adoptanteService.listar())
        );

        // Mostrar nombre, especie e ID del animal
        cmbAnimal.setConverter(new StringConverter<>() {
            @Override
            public String toString(Animal animal) {
                return animal == null ? "" :
                        animal.getNombre() + " (" + animal.getEspecie()
                                + ") - " + animal.getId().toHexString();
            }

            @Override
            public Animal fromString(String texto) {
                return null;
            }
        });

        // Mostrar nombre y DNI del adoptante
        cmbAdoptante.setConverter(new StringConverter<>() {
            @Override
            public String toString(Adoptante adoptante) {
                return adoptante == null ? "" :
                        adoptante.getNombre() + " "
                                + adoptante.getApellido1() + " ("
                                + adoptante.getDni() + ")";
            }

            @Override
            public Adoptante fromString(String texto) {
                return null;
            }
        });

        cmbAnimal.setPromptText("Selecciona un animal");
        cmbAdoptante.setPromptText("Selecciona un adoptante");

        TextArea txtObservaciones = new TextArea();

        txtObservaciones.setPrefRowCount(3);

        if (!esNueva) {
            cmbAnimal.setValue(
                    animalService.buscarPorId(adopcionOriginal.getAnimalId())
            );

            cmbAdoptante.setValue(
                    adoptanteService.buscarPorDni(adopcionOriginal.getDniAdoptante())
            );

            cmbAnimal.setDisable(true);
            cmbAdoptante.setDisable(true);

            txtObservaciones.setText(adopcionOriginal.getObservaciones());
        }

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);

        formulario.addRow(0, new Label("Animal:"), cmbAnimal);
        formulario.addRow(1, new Label("Adoptante:"), cmbAdoptante);
        formulario.addRow(2, new Label("Observaciones:"), txtObservaciones);

        dialogo.getDialogPane().setContent(formulario);

        Optional<ButtonType> resultado = dialogo.showAndWait();

        if (resultado.isPresent() && resultado.get() == botonGuardar) {
            try {
                Adopcion adopcion = new Adopcion();

                if (esNueva) {
                    Animal animalSeleccionado = cmbAnimal.getValue();
                    Adoptante adoptanteSeleccionado = cmbAdoptante.getValue();

                    if (animalSeleccionado == null) {
                        throw new IllegalArgumentException("Debes seleccionar un animal");
                    }

                    if (adoptanteSeleccionado == null) {
                        throw new IllegalArgumentException("Debes seleccionar un adoptante");
                    }

                    adopcion.setAnimalId(animalSeleccionado.getId());
                    adopcion.setDniAdoptante(adoptanteSeleccionado.getDni());
                    adopcion.setObservaciones(txtObservaciones.getText().trim());
                    adopcion.setSeguimiento(new ArrayList<>());

                    adopcionService.crear(adopcion);

                    mostrarInformacion("Solicitud creada correctamente");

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
        confirmacion.setTitle("Dar de baja solicitud");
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

    private void filtrarAdopciones(String texto) {
        String busqueda = texto.trim().toLowerCase(Locale.ROOT);

        adopcionesFiltradas.setPredicate(adopcion -> {
            if (busqueda.isEmpty()) {
                return true;
            }

            return contiene(adopcion.getId(), busqueda)
                    || contiene(adopcion.getAnimalId(), busqueda)
                    || contiene(adopcion.getDniAdoptante(), busqueda)
                    || contiene(adopcion.getEstado(), busqueda)
                    || contiene(adopcion.getFechaSolicitud(), busqueda)
                    || contiene(adopcion.getFechaResolucion(), busqueda)
                    || contiene(adopcion.getObservaciones(), busqueda)
                    || contiene(adopcion.getSeguimiento(), busqueda);
        });
    }

    private boolean contiene(Object valor, String busqueda) {
        return valor != null
                && valor.toString().toLowerCase(Locale.ROOT).contains(busqueda);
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