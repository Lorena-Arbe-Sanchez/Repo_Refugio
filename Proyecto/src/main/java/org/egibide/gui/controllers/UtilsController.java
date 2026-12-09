package org.egibide.gui.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.egibide.models.Adopcion;
import org.egibide.models.Adoptante;
import org.egibide.models.Animal;
import org.egibide.services.AdopcionService;
import org.egibide.services.AdoptanteService;
import org.egibide.services.AnimalService;
import org.egibide.utils.Exportaciones;
import org.egibide.utils.Metadatos;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class UtilsController {

    @FXML
    private ComboBox<String> cmbColeccion;
    @FXML
    private ComboBox<String> cmbFormato;
    @FXML
    private ComboBox<String> cmbInforme;

    @FXML
    private TextArea areaMetadatos;
    @FXML
    private TextArea areaInforme;

    private final AnimalService animalService = new AnimalService();
    private final AdoptanteService adoptanteService = new AdoptanteService();
    private final AdopcionService adopcionService = new AdopcionService();

    private final DateTimeFormatter formatoFecha =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {

        cmbColeccion.setItems(FXCollections.observableArrayList(
                "Animales",
                "Adoptantes",
                "Adopciones",
                "Refugio",
                "Todas las colecciones"
        ));

        cmbFormato.setItems(FXCollections.observableArrayList(
                "XML",
                "JSON",
                "XML y JSON"
        ));

        cmbInforme.setItems(FXCollections.observableArrayList(
                "Histórico de adoptante",
                "Estadísticas del refugio",
                "Estadísticas de adopciones"
        ));
    }

    // Exportar colecciones
    @FXML
    private void exportarDatos() {

        String coleccion = cmbColeccion.getValue();
        String formato = cmbFormato.getValue();

        if (coleccion == null || formato == null) {
            mostrarAviso("Selecciona una colección y un formato");
            return;
        }

        try {

            if (coleccion.equals("Todas las colecciones")) {

                switch (formato) {
                    case "XML":
                        Exportaciones.exportarTodoXML();
                        break;

                    case "JSON":
                        Exportaciones.exportarTodoJSON();
                        break;

                    case "XML y JSON":
                        Exportaciones.exportarTodoXMLyJSON();
                        break;
                }

            } else {
                exportarColeccion(coleccion, formato);
            }

            mostrarInformacion(
                    "Se ha ejecutado la exportación.\n" +
                            "Los archivos se guardan en la carpeta 'datos'."
            );

        } catch (Exception e) {
            mostrarError("Error al exportar los datos: " + e.getMessage());
        }
    }

    // Exportar una colección en el formato seleccionado
    private void exportarColeccion(String coleccion, String formato) {

        switch (coleccion) {

            case "Animales":
                if (formato.equals("XML") || formato.equals("XML y JSON")) {
                    Exportaciones.exportarAnimalesXML();
                }
                if (formato.equals("JSON") || formato.equals("XML y JSON")) {
                    Exportaciones.exportarAnimalesJSON();
                }
                break;

            case "Adoptantes":
                if (formato.equals("XML") || formato.equals("XML y JSON")) {
                    Exportaciones.exportarAdoptantesXML();
                }
                if (formato.equals("JSON") || formato.equals("XML y JSON")) {
                    Exportaciones.exportarAdoptantesJSON();
                }
                break;

            case "Adopciones":
                if (formato.equals("XML") || formato.equals("XML y JSON")) {
                    Exportaciones.exportarAdopcionesXML();
                }
                if (formato.equals("JSON") || formato.equals("XML y JSON")) {
                    Exportaciones.exportarAdopcionesJSON();
                }
                break;

            case "Refugio":
                if (formato.equals("XML") || formato.equals("XML y JSON")) {
                    Exportaciones.exportarRefugioXML();
                }
                if (formato.equals("JSON") || formato.equals("XML y JSON")) {
                    Exportaciones.exportarRefugioJSON();
                }
                break;
        }
    }

    // Generar el informe seleccionado
    @FXML
    private void generarInforme() {

        String informe = cmbInforme.getValue();

        if (informe == null) {
            mostrarAviso("Selecciona el tipo de informe");
            return;
        }

        switch (informe) {

            case "Histórico de adoptante":
                generarHistoricoAdoptante();
                break;

            case "Estadísticas del refugio":
                generarEstadisticasRefugio();
                break;

            case "Estadísticas de adopciones":
                generarEstadisticasAdopciones();
                break;
        }
    }

    // Generar el histórico de solicitudes de un adoptante
    private void generarHistoricoAdoptante() {

        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setTitle("Histórico de adoptante");
        dialogo.setHeaderText("Introduce el DNI del adoptante");
        dialogo.setContentText("DNI:");

        Optional<String> resultado = dialogo.showAndWait();

        if (resultado.isEmpty() || resultado.get().isBlank()) {
            return;
        }

        try {

            String dni = resultado.get().trim().toUpperCase();
            Adoptante adoptante = adoptanteService.buscarPorDni(dni);

            if (adoptante == null) {
                mostrarAviso("No existe ningún adoptante con ese DNI");
                return;
            }

            Date[] periodo = seleccionarPeriodo();

            if (periodo == null) {
                return;
            }

            Date desde = periodo[0];
            Date hasta = periodo[1];
            Date limite = sumarDia(hasta);

            List<Adopcion> resultados = adopcionService.buscarPorAdoptante(dni)
                    .stream()
                    .filter(a -> a.getFechaSolicitud() != null)
                    .filter(a -> !a.getFechaSolicitud().before(desde)
                            && a.getFechaSolicitud().before(limite))
                    .collect(Collectors.toList());

            Map<String, Object> informe = new LinkedHashMap<>();

            informe.put("dniAdoptante", dni);
            informe.put("nombre",
                    adoptante.getNombre() + " " + adoptante.getApellido1());
            informe.put("fechaDesde", formatearFecha(desde));
            informe.put("fechaHasta", formatearFecha(hasta));

            List<Map<String, Object>> registros = new ArrayList<>();
            StringBuilder texto = new StringBuilder();

            texto.append("HISTÓRICO DE ADOPTANTE\n");
            texto.append("==============================\n");
            texto.append("Adoptante: ")
                    .append(adoptante.getNombre()).append(" ")
                    .append(adoptante.getApellido1()).append("\n");
            texto.append("DNI: ").append(dni).append("\n");
            texto.append("Periodo: ").append(formatearFecha(desde))
                    .append(" - ").append(formatearFecha(hasta)).append("\n");
            texto.append("Solicitudes encontradas: ")
                    .append(resultados.size()).append("\n\n");

            for (Adopcion adopcion : resultados) {

                Map<String, Object> registro = new LinkedHashMap<>();

                registro.put("idAdopcion", adopcion.getId().toString());
                registro.put("animalId", adopcion.getAnimalId().toString());
                registro.put("fechaSolicitud",
                        formatearFecha(adopcion.getFechaSolicitud()));
                registro.put("fechaResolucion",
                        formatearFecha(adopcion.getFechaResolucion()));
                registro.put("estado", adopcion.getEstado());
                registro.put("observaciones", adopcion.getObservaciones());

                registros.add(registro);

                texto.append("ID adopción: ").append(adopcion.getId()).append("\n");
                texto.append("ID animal: ").append(adopcion.getAnimalId()).append("\n");
                texto.append("Fecha solicitud: ")
                        .append(formatearFecha(adopcion.getFechaSolicitud())).append("\n");
                texto.append("Fecha resolución: ")
                        .append(formatearFecha(adopcion.getFechaResolucion())).append("\n");
                texto.append("Estado: ").append(adopcion.getEstado()).append("\n");
                texto.append("Observaciones: ")
                        .append(adopcion.getObservaciones()).append("\n\n");
            }

            informe.put("solicitudes", registros);
            informe.put("totalSolicitudes", resultados.size());

            Exportaciones.exportarInformeXML("HistoricoAdoptante.xml", informe);
            Exportaciones.exportarInformeJSON("HistoricoAdoptante.json", informe);

            mostrarResultado(texto.toString());

        } catch (Exception e) {
            mostrarError("Error al generar el histórico: " + e.getMessage());
        }
    }

    // Generar las estadísticas generales del refugio
    private void generarEstadisticasRefugio() {

        Date[] periodo = seleccionarPeriodo();

        if (periodo == null) {
            return;
        }

        try {

            Date desde = periodo[0];
            Date hasta = periodo[1];
            Date limite = sumarDia(hasta);

            List<Animal> animales = animalService.listar();
            List<Adopcion> adopciones = adopcionService.listar();

            List<Animal> ingresos = animales.stream()
                    .filter(a -> a.getFechaIngreso() != null)
                    .filter(a -> !a.getFechaIngreso().before(desde)
                            && a.getFechaIngreso().before(limite))
                    .collect(Collectors.toList());

            List<Adopcion> aprobadas = adopciones.stream()
                    .filter(a -> "aprobada".equalsIgnoreCase(a.getEstado()))
                    .filter(a -> a.getFechaResolucion() != null)
                    .filter(a -> !a.getFechaResolucion().before(desde)
                            && a.getFechaResolucion().before(limite))
                    .collect(Collectors.toList());

            long animalesConSolicitudes = adopciones.stream()
                    .filter(a -> a.getFechaSolicitud() != null)
                    .filter(a -> !a.getFechaSolicitud().before(desde)
                            && a.getFechaSolicitud().before(limite))
                    .map(Adopcion::getAnimalId)
                    .distinct()
                    .count();

            Map<String, Long> especies = ingresos.stream()
                    .filter(a -> a.getEspecie() != null)
                    .collect(Collectors.groupingBy(
                            Animal::getEspecie,
                            TreeMap::new,
                            Collectors.counting()
                    ));

            Map<String, Object> informe = new LinkedHashMap<>();

            informe.put("fechaDesde", formatearFecha(desde));
            informe.put("fechaHasta", formatearFecha(hasta));
            informe.put("animalesIngresados", ingresos.size());
            informe.put("adopcionesAprobadas", aprobadas.size());
            informe.put("animalesReservados", animalesConSolicitudes);
            informe.put("especies", especies);

            StringBuilder texto = new StringBuilder();

            texto.append("ESTADÍSTICAS DEL REFUGIO\n");
            texto.append("==============================\n");
            texto.append("Periodo: ").append(formatearFecha(desde))
                    .append(" - ").append(formatearFecha(hasta)).append("\n\n");
            texto.append("Animales ingresados: ").append(ingresos.size()).append("\n");
            texto.append("Adopciones aprobadas: ").append(aprobadas.size()).append("\n");
            texto.append("Animales con solicitudes en el periodo: ")
                    .append(animalesConSolicitudes).append("\n\n");
            texto.append("ESPECIES MÁS FRECUENTES\n");

            especies.forEach((especie, cantidad) ->
                    texto.append(especie).append(": ")
                            .append(cantidad).append("\n"));

            Exportaciones.exportarInformeXML("EstadisticasRefugio.xml", informe);
            Exportaciones.exportarInformeJSON("EstadisticasRefugio.json", informe);

            mostrarResultado(texto.toString());

        } catch (Exception e) {
            mostrarError("Error al calcular las estadísticas: " + e.getMessage());
        }
    }

    // Generar las estadísticas de las solicitudes de adopción
    private void generarEstadisticasAdopciones() {

        Date[] periodo = seleccionarPeriodo();

        if (periodo == null) {
            return;
        }

        try {

            Date desde = periodo[0];
            Date hasta = periodo[1];
            Date limite = sumarDia(hasta);

            List<Adopcion> adopciones = adopcionService.listar();

            List<Adopcion> resueltas = adopciones.stream()
                    .filter(a -> a.getFechaResolucion() != null)
                    .filter(a -> !a.getFechaResolucion().before(desde)
                            && a.getFechaResolucion().before(limite))
                    .filter(a -> "aprobada".equalsIgnoreCase(a.getEstado())
                            || "rechazada".equalsIgnoreCase(a.getEstado()))
                    .collect(Collectors.toList());

            long aprobadas = resueltas.stream()
                    .filter(a -> "aprobada".equalsIgnoreCase(a.getEstado()))
                    .count();

            long rechazadas = resueltas.stream()
                    .filter(a -> "rechazada".equalsIgnoreCase(a.getEstado()))
                    .count();

            double porcentajeAprobadas = resueltas.isEmpty()
                    ? 0 : aprobadas * 100.0 / resueltas.size();

            double porcentajeRechazadas = resueltas.isEmpty()
                    ? 0 : rechazadas * 100.0 / resueltas.size();

            long sumaDias = 0;
            int totalDias = 0;

            for (Adopcion adopcion : resueltas) {

                if (!"aprobada".equalsIgnoreCase(adopcion.getEstado())) {
                    continue;
                }

                Animal animal = animalService.buscarPorId(adopcion.getAnimalId());

                if (animal != null && animal.getFechaIngreso() != null) {

                    long diferencia = adopcion.getFechaResolucion().getTime()
                            - animal.getFechaIngreso().getTime();

                    sumaDias += diferencia / (1000L * 60 * 60 * 24);
                    totalDias++;
                }
            }

            double mediaDias = totalDias == 0
                    ? 0 : (double) sumaDias / totalDias;

            Map<String, Object> informe = new LinkedHashMap<>();

            informe.put("fechaDesde", formatearFecha(desde));
            informe.put("fechaHasta", formatearFecha(hasta));
            informe.put("solicitudesResueltas", resueltas.size());
            informe.put("aprobadas", aprobadas);
            informe.put("rechazadas", rechazadas);
            informe.put("porcentajeAprobadas", porcentajeAprobadas);
            informe.put("porcentajeRechazadas", porcentajeRechazadas);
            informe.put("tiempoMedioAdopcionDias", mediaDias);

            String texto = String.format(
                    Locale.ROOT,
                    """
                            ESTADÍSTICAS DE ADOPCIONES
                            ==============================
                            Periodo: %s - %s
                            
                            Solicitudes resueltas: %d
                            Aprobadas: %d
                            Porcentaje aprobadas: %.2f%%
                            Rechazadas: %d
                            Porcentaje rechazadas: %.2f%%
                            Tiempo medio hasta la adopción: %.2f días
                            """,
                    formatearFecha(desde),
                    formatearFecha(hasta),
                    resueltas.size(),
                    aprobadas,
                    porcentajeAprobadas,
                    rechazadas,
                    porcentajeRechazadas,
                    mediaDias
            );

            Exportaciones.exportarInformeXML("EstadisticasAdopciones.xml", informe);
            Exportaciones.exportarInformeJSON("EstadisticasAdopciones.json", informe);

            mostrarResultado(texto);

        } catch (Exception e) {
            mostrarError("Error al calcular las estadísticas: " + e.getMessage());
        }
    }

    // Seleccionar el periodo del informe
    private Date[] seleccionarPeriodo() {

        DatePicker fechaDesde = new DatePicker();
        DatePicker fechaHasta = new DatePicker();

        GridPane contenido = new GridPane();
        contenido.setHgap(10);
        contenido.setVgap(12);

        contenido.add(new Label("Fecha inicial:"), 0, 0);
        contenido.add(fechaDesde, 1, 0);
        contenido.add(new Label("Fecha final:"), 0, 1);
        contenido.add(fechaHasta, 1, 1);

        Dialog<Date[]> dialogo = new Dialog<>();
        dialogo.setTitle("Seleccionar periodo");
        dialogo.setHeaderText("Indica las fechas del informe");
        dialogo.getDialogPane().setContent(contenido);
        dialogo.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL
        );

        dialogo.setResultConverter(boton -> {

            if (boton == ButtonType.OK
                    && fechaDesde.getValue() != null
                    && fechaHasta.getValue() != null) {

                LocalDate desde = fechaDesde.getValue();
                LocalDate hasta = fechaHasta.getValue();

                if (hasta.isBefore(desde)) {
                    return null;
                }

                return new Date[]{
                        convertirFecha(desde),
                        convertirFecha(hasta)
                };
            }

            return null;
        });

        Optional<Date[]> resultado = dialogo.showAndWait();

        if (resultado.isEmpty()) {
            return null;
        }

        if (resultado.get() == null) {
            mostrarAviso("Selecciona ambas fechas y comprueba que la fecha final no sea anterior a la inicial");
            return null;
        }

        return resultado.get();
    }

    // Convertir LocalDate a Date
    private Date convertirFecha(LocalDate fecha) {

        return Date.from(
                fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()
        );
    }

    // Sumar un día para incluir todos los datos el día final
    private Date sumarDia(Date fecha) {

        Calendar calendario = Calendar.getInstance();
        calendario.setTime(fecha);
        calendario.add(Calendar.DAY_OF_MONTH, 1);

        return calendario.getTime();
    }

    // Formatear fechas
    private String formatearFecha(Date fecha) {

        if (fecha == null) {
            return null;
        }

        return fecha.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .format(formatoFecha);
    }

    // Consultar metadatos
    @FXML
    private void consultarMetadatos() {

        areaMetadatos.setText(Metadatos.obtenerMetadatos());
    }

    // Exportar metadatos
    @FXML
    private void exportarMetadatos() {

        Metadatos.exportarMetadatos();

        mostrarInformacion(
                "Se ha ejecutado la exportación de metadatos.\n" +
                        "El archivo se guarda en 'datos/metadatos'."
        );
    }

    // Mostrar el resultado de un informe
    private void mostrarResultado(String texto) {

        areaInforme.setText(texto);
    }

    // Mostrar información
    private void mostrarInformacion(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Operación completada");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Mostrar aviso
    private void mostrarAviso(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Mostrar error
    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}