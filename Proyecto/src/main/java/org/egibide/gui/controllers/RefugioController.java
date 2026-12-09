package org.egibide.gui.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.egibide.models.Refugio;
import org.egibide.services.RefugioService;

import java.time.ZoneId;
import java.util.Date;

public class RefugioController {

    @FXML
    private Label lblNombre;

    @FXML
    private Label lblRazonSocial;

    @FXML
    private Label lblDireccion;

    @FXML
    private Label lblCif;

    @FXML
    private Label lblTelefono;

    @FXML
    private Label lblCorreo;

    @FXML
    private Label lblFechaApertura;

    private final RefugioService refugioService = new RefugioService();

    private Refugio refugioActual;

    @FXML
    public void initialize() {
        cargarRefugio();
    }

    // Consultar datos del refugio
    private void cargarRefugio() {
        try {
            refugioActual = refugioService.buscar();

            if (refugioActual == null) {
                mostrarAviso("No hay datos del refugio configurados.");
                return;
            }

            lblNombre.setText(refugioActual.getNombre());
            lblRazonSocial.setText(refugioActual.getRazonSocial());
            lblDireccion.setText(refugioActual.getDireccion());
            lblCif.setText(refugioActual.getCif());
            lblTelefono.setText(refugioActual.getTelefono());
            lblCorreo.setText(refugioActual.getCorreo());

            if (refugioActual.getFechaApertura() != null) {
                lblFechaApertura.setText(
                        refugioActual.getFechaApertura().toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                                .toString()
                );
            } else {
                lblFechaApertura.setText("-");
            }

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // Modificar datos del refugio
    @FXML
    private void modificarRefugio() {

        if (refugioActual == null) {
            mostrarAviso("No hay ningún refugio que modificar.");
            return;
        }

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Modificar refugio");
        dialogo.setHeaderText("Modifica los datos del refugio.");

        ButtonType botonGuardar = new ButtonType(
                "Guardar", ButtonBar.ButtonData.OK_DONE
        );

        dialogo.getDialogPane().getButtonTypes().addAll(
                botonGuardar, ButtonType.CANCEL
        );

        TextField txtNombre = new TextField(refugioActual.getNombre());
        TextField txtRazonSocial = new TextField(refugioActual.getRazonSocial());
        TextField txtDireccion = new TextField(refugioActual.getDireccion());
        TextField txtCif = new TextField(refugioActual.getCif());
        TextField txtTelefono = new TextField(refugioActual.getTelefono());
        TextField txtCorreo = new TextField(refugioActual.getCorreo());

        DatePicker fechaApertura = new DatePicker();

        if (refugioActual.getFechaApertura() != null) {
            fechaApertura.setValue(
                    refugioActual.getFechaApertura().toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
            );
        }

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);

        formulario.addRow(0, new Label("Nombre:"), txtNombre);
        formulario.addRow(1, new Label("Razón social:"), txtRazonSocial);
        formulario.addRow(2, new Label("Dirección:"), txtDireccion);
        formulario.addRow(3, new Label("CIF:"), txtCif);
        formulario.addRow(4, new Label("Teléfono:"), txtTelefono);
        formulario.addRow(5, new Label("Correo:"), txtCorreo);
        formulario.addRow(6, new Label("Fecha de apertura:"), fechaApertura);

        dialogo.getDialogPane().setContent(formulario);

        dialogo.showAndWait().ifPresent(resultado -> {
            if (resultado == botonGuardar) {
                try {
                    Refugio refugio = new Refugio();

                    refugio.setId(refugioActual.getId());
                    refugio.setNombre(txtNombre.getText().trim());
                    refugio.setRazonSocial(txtRazonSocial.getText().trim());
                    refugio.setDireccion(txtDireccion.getText().trim());
                    refugio.setCif(txtCif.getText().trim());
                    refugio.setTelefono(txtTelefono.getText().trim());
                    refugio.setCorreo(txtCorreo.getText().trim());

                    if (fechaApertura.getValue() != null) {
                        Date fecha = Date.from(
                                fechaApertura.getValue()
                                        .atStartOfDay(ZoneId.systemDefault())
                                        .toInstant()
                        );

                        refugio.setFechaApertura(fecha);
                    }

                    refugioService.guardar(refugio);

                    mostrarInformacion("Datos del refugio actualizados correctamente.");
                    cargarRefugio();

                } catch (Exception e) {
                    mostrarError(e.getMessage());
                }
            }
        });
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
                mensaje != null ? mensaje : "Error inesperado."
        );
        alerta.showAndWait();
    }
}