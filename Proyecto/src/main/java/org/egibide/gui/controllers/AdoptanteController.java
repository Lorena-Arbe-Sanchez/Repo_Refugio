package org.egibide.gui.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.bson.Document;
import org.egibide.models.Adoptante;
import org.egibide.services.AdoptanteService;

import java.util.Locale;
import java.util.Optional;

/* TODO
¿Qué significa consultar una adopción histórica tras la baja?
Imagina este caso:
1. Registras a una adoptante con DNI 12345678Z.
2. Esa persona realiza una solicitud de adopción.
3. La solicitud se rechaza o se aprueba.
4. Tiempo después, das de baja a esa adoptante.
La adopción debe seguir apareciendo en el historial, conservando el DNI de la persona que la realizó.

¿Por qué? Porque dar de baja a un adoptante no significa borrar su historial. En tu proyecto utilizas bajas lógicas (eliminado = true), por lo que los datos históricos deben conservarse.

Por tanto, la prueba consiste en:
- Crear un adoptante.
- Crear una solicitud de adopción y resolverla.
- Dar de baja al adoptante.
- Entrar en adopciones y comprobar que la solicitud sigue apareciendo con su DNI.
Comportamiento esperado
 La adopción debe seguir existiendo y conservar su referencia al adoptante, aunque este ya no aparezca en el listado de adoptantes activos.
 */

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

    @FXML
    private TextField txtBuscar;

    private final AdoptanteService adoptanteService = new AdoptanteService();

    private final ObservableList<Adoptante> listaAdoptantes =
            FXCollections.observableArrayList();

    private FilteredList<Adoptante> adoptantesFiltrados;

    @FXML
    public void initialize() {
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido1.setCellValueFactory(new PropertyValueFactory<>("apellido1"));
        colApellido2.setCellValueFactory(new PropertyValueFactory<>("apellido2"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        adoptantesFiltrados = new FilteredList<>(listaAdoptantes, adoptante -> true);
        tablaAdoptantes.setItems(adoptantesFiltrados);

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) ->
                filtrarAdoptantes(nuevo)
        );

        cargarAdoptantes();
    }

    private void cargarAdoptantes() {
        listaAdoptantes.setAll(adoptanteService.listar());
    }

    // Crear adoptante
    @FXML
    private void crearAdoptante() {
        mostrarFormulario(null);
    }

    // Modificar adoptante seleccionado
    @FXML
    private void modificarAdoptante() {
        Adoptante adoptante = tablaAdoptantes.getSelectionModel().getSelectedItem();

        if (adoptante == null) {
            mostrarAviso("Selecciona un adoptante para modificar.");
            return;
        }

        mostrarFormulario(adoptante);
    }

    // Formulario común para crear y modificar
    private void mostrarFormulario(Adoptante adoptanteOriginal) {

        boolean esNuevo = adoptanteOriginal == null;

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle(esNuevo ? "Añadir adoptante" : "Modificar adoptante");
        dialogo.setHeaderText(esNuevo
                ? "Introduce los datos del nuevo adoptante."
                : "Modifica los datos del adoptante.");

        ButtonType botonGuardar = new ButtonType(
                "Guardar", ButtonBar.ButtonData.OK_DONE
        );

        dialogo.getDialogPane().getButtonTypes().addAll(
                botonGuardar, ButtonType.CANCEL
        );

        TextField txtDni = new TextField();
        TextField txtNombre = new TextField();
        TextField txtApellido1 = new TextField();
        TextField txtApellido2 = new TextField();
        TextField txtTelefono = new TextField();
        TextField txtDireccion = new TextField();
        TextField txtEmail = new TextField();

        TextField txtTipoAnimal = new TextField();
        TextField txtTamanoPreferido = new TextField();

        if (!esNuevo) {
            txtDni.setText(adoptanteOriginal.getDni());
            txtDni.setDisable(true);

            txtNombre.setText(adoptanteOriginal.getNombre());
            txtApellido1.setText(adoptanteOriginal.getApellido1());
            txtApellido2.setText(adoptanteOriginal.getApellido2());
            txtTelefono.setText(adoptanteOriginal.getTelefono());
            txtDireccion.setText(adoptanteOriginal.getDireccion());
            txtEmail.setText(adoptanteOriginal.getEmail());

            Document preferencias = adoptanteOriginal.getPreferenciasAdopcion();

            if (preferencias != null) {
                txtTipoAnimal.setText(
                        preferencias.getString("tipoAnimal") != null
                                ? preferencias.getString("tipoAnimal") : ""
                );

                txtTamanoPreferido.setText(
                        preferencias.getString("tamanoPreferido") != null
                                ? preferencias.getString("tamanoPreferido") : ""
                );
            }
        }

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);

        formulario.addRow(0, new Label("DNI:"), txtDni);
        formulario.addRow(1, new Label("Nombre:"), txtNombre);
        formulario.addRow(2, new Label("Primer apellido:"), txtApellido1);
        formulario.addRow(3, new Label("Segundo apellido:"), txtApellido2);
        formulario.addRow(4, new Label("Teléfono:"), txtTelefono);
        formulario.addRow(5, new Label("Dirección:"), txtDireccion);
        formulario.addRow(6, new Label("Email:"), txtEmail);
        formulario.addRow(7, new Label("Tipo de animal preferido:"), txtTipoAnimal);
        formulario.addRow(8, new Label("Tamaño preferido:"), txtTamanoPreferido);

        dialogo.getDialogPane().setContent(formulario);

        Optional<ButtonType> resultado = dialogo.showAndWait();

        if (resultado.isPresent() && resultado.get() == botonGuardar) {
            try {
                Adoptante adoptante = new Adoptante();

                adoptante.setDni(txtDni.getText().trim());
                adoptante.setNombre(txtNombre.getText().trim());
                adoptante.setApellido1(txtApellido1.getText().trim());
                adoptante.setApellido2(txtApellido2.getText().trim());
                adoptante.setTelefono(txtTelefono.getText().trim());
                adoptante.setDireccion(txtDireccion.getText().trim());
                adoptante.setEmail(txtEmail.getText().trim());

                String tipoAnimal = txtTipoAnimal.getText().trim();
                String tamanoPreferido = txtTamanoPreferido.getText().trim();

                if (!tipoAnimal.isBlank() || !tamanoPreferido.isBlank()) {
                    Document preferencias = new Document();

                    if (!tipoAnimal.isBlank()) {
                        preferencias.append("tipoAnimal", tipoAnimal);
                    }

                    if (!tamanoPreferido.isBlank()) {
                        preferencias.append("tamanoPreferido", tamanoPreferido);
                    }

                    adoptante.setPreferenciasAdopcion(preferencias);
                }

                if (esNuevo) {
                    adoptanteService.crear(adoptante);
                    mostrarInformacion("Adoptante creado correctamente.");
                } else {
                    boolean correcto = adoptanteService.actualizar(
                            adoptanteOriginal.getDni(),
                            adoptante
                    );

                    if (correcto) {
                        mostrarInformacion("Adoptante modificado correctamente.");
                    } else {
                        mostrarAviso("No se ha podido modificar el adoptante.");
                    }
                }

                cargarAdoptantes();

            } catch (Exception e) {
                mostrarError(e.getMessage());
            }
        }
    }

    // Dar de baja adoptante seleccionado
    @FXML
    private void darDeBaja() {

        Adoptante adoptante = tablaAdoptantes.getSelectionModel().getSelectedItem();

        if (adoptante == null) {
            mostrarAviso("Selecciona un adoptante para dar de baja.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Dar de baja adoptante");
        confirmacion.setHeaderText("¿Quieres dar de baja a este adoptante?");
        confirmacion.setContentText(
                adoptante.getNombre() + " " + adoptante.getApellido1()
                        + " (" + adoptante.getDni() + ")"
        );

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean correcto = adoptanteService.darDeBaja(adoptante.getDni());

                if (correcto) {
                    mostrarInformacion("Adoptante dado de baja correctamente.");
                    cargarAdoptantes();
                } else {
                    mostrarAviso("No se ha podido dar de baja al adoptante.");
                }

            } catch (Exception e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void filtrarAdoptantes(String texto) {
        String busqueda = texto.trim().toLowerCase(Locale.ROOT);

        adoptantesFiltrados.setPredicate(adoptante -> {
            if (busqueda.isEmpty()) {
                return true;
            }

            return contiene(adoptante.getDni(), busqueda)
                    || contiene(adoptante.getNombre(), busqueda)
                    || contiene(adoptante.getApellido1(), busqueda)
                    || contiene(adoptante.getApellido2(), busqueda)
                    || contiene(adoptante.getTelefono(), busqueda)
                    || contiene(adoptante.getDireccion(), busqueda)
                    || contiene(adoptante.getEmail(), busqueda)
                    || contiene(adoptante.getFechaRegistro(), busqueda)
                    || contiene(adoptante.getPreferenciasAdopcion(), busqueda);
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