package org.egibide.utils;

import org.bson.types.ObjectId;
import org.egibide.models.Adopcion;
import org.egibide.models.Adoptante;
import org.egibide.models.Animal;
import org.egibide.services.AdopcionService;
import org.egibide.services.AdoptanteService;
import org.egibide.services.AnimalService;

import java.util.*;
import java.util.stream.Collectors;

public class Busquedas {

    // Búsqueda avanzada de animales
    public static void busquedaAvanzadaAnimales(Scanner sc, AnimalService service) {

        int opcion;

        do {

            System.out.println("\n===== BÚSQUEDA AVANZADA DE ANIMALES =====");
            System.out.println("1. Buscar por nombre");
            System.out.println("2. Buscar por especie");
            System.out.println("3. Buscar por raza");
            System.out.println("4. Buscar por edad");
            System.out.println("5. Buscar por estado");
            System.out.println("0. Volver");

            opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige un criterio de búsqueda: ");

            try {

                List<Animal> resultados = new ArrayList<>();

                switch (opcion) {

                    case 1:
                        String nombre = FuncionesAuxiliares.leerTexto(sc, "Nombre: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getNombre(), nombre))
                                .collect(Collectors.toList());
                        break;

                    case 2:
                        String especie = FuncionesAuxiliares.leerTexto(sc, "Especie: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getEspecie(), especie))
                                .collect(Collectors.toList());
                        break;

                    case 3:
                        String raza = FuncionesAuxiliares.leerTexto(sc, "Raza: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getRaza(), raza))
                                .collect(Collectors.toList());
                        break;

                    case 4:
                        int edad = FuncionesAuxiliares.leerEdad(sc);
                        resultados = service.listar().stream()
                                .filter(a -> a.getEdad() != null && a.getEdad() == edad)
                                .collect(Collectors.toList());
                        break;

                    case 5:
                        System.out.println("Estados: disponible, reservado, adoptado, tratamiento");
                        String estado = FuncionesAuxiliares.leerTexto(sc, "Estado: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getEstado(), estado))
                                .collect(Collectors.toList());
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("⚠️ Opción no válida.");
                        continue;
                }

                if (opcion != 0) {

                    System.out.println("\nAnimales encontrados: " + resultados.size() + "\n");

                    for (Animal animal : resultados) {
                        FuncionesAuxiliares.mostrarAnimal(animal);
                    }
                }

            } catch (Exception e) {
                System.out.println("❌ Error en la búsqueda: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // Búsqueda avanzada de adoptantes
    public static void busquedaAvanzadaAdoptantes(Scanner sc, AdoptanteService service) {

        int opcion;

        do {

            System.out.println("\n===== BÚSQUEDA AVANZADA DE ADOPTANTES =====");
            System.out.println("1. Buscar por DNI/NIE");
            System.out.println("2. Buscar por nombre");
            System.out.println("3. Buscar por primer apellido");
            System.out.println("4. Buscar por segundo apellido");
            System.out.println("5. Buscar por tipo de animal preferido");
            System.out.println("6. Buscar por tamaño preferido");
            System.out.println("0. Volver");

            opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige un criterio de búsqueda: ");

            try {

                List<Adoptante> resultados = new ArrayList<>();

                switch (opcion) {

                    case 1:
                        String dni = FuncionesAuxiliares.leerTexto(sc, "DNI/NIE: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getDni(), dni))
                                .collect(Collectors.toList());
                        break;

                    case 2:
                        String nombre = FuncionesAuxiliares.leerTexto(sc, "Nombre: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getNombre(), nombre))
                                .collect(Collectors.toList());
                        break;

                    case 3:
                        String apellido1 = FuncionesAuxiliares.leerTexto(sc, "Primer apellido: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getApellido1(), apellido1))
                                .collect(Collectors.toList());
                        break;

                    case 4:
                        String apellido2 = FuncionesAuxiliares.leerTexto(sc, "Segundo apellido: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getApellido2(), apellido2))
                                .collect(Collectors.toList());
                        break;

                    case 5:
                        String tipoAnimal = FuncionesAuxiliares.leerTexto(sc, "Tipo de animal preferido: ");
                        resultados = service.listar().stream()
                                .filter(a -> a.getPreferenciasAdopcion() != null
                                        && FuncionesAuxiliares.contiene(a.getPreferenciasAdopcion().getString("tipoAnimal"), tipoAnimal))
                                .collect(Collectors.toList());
                        break;

                    case 6:
                        String tamano = FuncionesAuxiliares.leerTexto(sc, "Tamaño preferido: ");
                        resultados = service.listar().stream()
                                .filter(a -> a.getPreferenciasAdopcion() != null
                                        && FuncionesAuxiliares.contiene(a.getPreferenciasAdopcion().getString("tamanoPreferido"), tamano))
                                .collect(Collectors.toList());
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("⚠️ Opción no válida.");
                        continue;
                }

                if (opcion != 0) {

                    System.out.println("\nAdoptantes encontrados: " + resultados.size() + "\n");

                    for (Adoptante adoptante : resultados) {
                        FuncionesAuxiliares.mostrarAdoptante(adoptante);
                    }
                }

            } catch (Exception e) {
                System.out.println("❌ Error en la búsqueda: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // Búsqueda avanzada de adopciones
    public static void busquedaAvanzadaAdopciones(Scanner sc, AdopcionService service,
                                                  AnimalService animalService) {

        int opcion;

        do {

            System.out.println("\n===== BÚSQUEDA AVANZADA DE ADOPCIONES =====");
            System.out.println("1. Buscar por animal");
            System.out.println("2. Buscar por adoptante");
            System.out.println("3. Buscar por fecha de solicitud");
            System.out.println("4. Buscar por estado");
            System.out.println("0. Volver");

            opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige un criterio de búsqueda: ");

            try {

                List<Adopcion> resultados = new ArrayList<>();

                switch (opcion) {

                    case 1:
                        ObjectId animalId = FuncionesAuxiliares.leerObjectId(sc, "ID del animal: ");
                        resultados = service.listar().stream()
                                .filter(a -> animalId.equals(a.getAnimalId()))
                                .collect(Collectors.toList());
                        break;

                    case 2:
                        String dni = FuncionesAuxiliares.leerTexto(sc, "DNI/NIE del adoptante: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getDniAdoptante(), dni))
                                .collect(Collectors.toList());
                        break;

                    case 3:
                        Date fecha = FuncionesAuxiliares.leerFecha(sc, "Fecha de solicitud (dd/MM/yyyy): ");

                        Calendar calendario = Calendar.getInstance();
                        calendario.setTime(fecha);
                        calendario.add(Calendar.DAY_OF_MONTH, 1);
                        Date limite = calendario.getTime();

                        resultados = service.listar().stream()
                                .filter(a -> a.getFechaSolicitud() != null
                                        && !a.getFechaSolicitud().before(fecha)
                                        && a.getFechaSolicitud().before(limite))
                                .collect(Collectors.toList());
                        break;

                    case 4:
                        System.out.println("Estados: pendiente, aprobada, rechazada");
                        String estado = FuncionesAuxiliares.leerTexto(sc, "Estado: ");
                        resultados = service.listar().stream()
                                .filter(a -> FuncionesAuxiliares.contiene(a.getEstado(), estado))
                                .collect(Collectors.toList());
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("⚠️ Opción no válida.");
                        continue;
                }

                if (opcion != 0) {

                    System.out.println("\nAdopciones encontradas: " + resultados.size() + "\n");

                    for (Adopcion adopcion : resultados) {
                        FuncionesAuxiliares.mostrarAdopcion(adopcion, animalService);
                    }
                }

            } catch (Exception e) {
                System.out.println("❌ Error en la búsqueda: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    // Histórico de solicitudes de un adoptante durante un periodo
    public static void historicoAdoptante(Scanner sc, AdoptanteService adoptanteService,
                                          AdopcionService adopcionService,
                                          AnimalService animalService) {

        try {
            System.out.println("\n===== HISTÓRICO DE ADOPTANTE =====");

            String dni = FuncionesAuxiliares.leerDni(sc, "DNI del adoptante: ");
            Adoptante adoptante = adoptanteService.buscarPorDni(dni);

            if (adoptante == null) {
                System.out.println("⚠️ No existe ese adoptante.");
                return;
            }

            Date desde = FuncionesAuxiliares.leerFecha(sc, "Fecha inicial (dd/MM/yyyy): ");
            Date hasta = FuncionesAuxiliares.leerFecha(sc, "Fecha final (dd/MM/yyyy): ");

            if (hasta.before(desde)) {
                System.out.println("⚠️ La fecha final no puede ser anterior a la inicial.");
                return;
            }

            Calendar calendario = Calendar.getInstance();
            calendario.setTime(hasta);
            calendario.add(Calendar.DAY_OF_MONTH, 1);
            Date limite = calendario.getTime();

            List<Adopcion> resultados = adopcionService.buscarPorAdoptante(dni)
                    .stream()
                    .filter(a -> a.getFechaSolicitud() != null)
                    .filter(a -> !a.getFechaSolicitud().before(desde)
                            && a.getFechaSolicitud().before(limite))
                    .collect(Collectors.toList());

            Map<String, Object> informe = new LinkedHashMap<>();
            informe.put("dniAdoptante", dni);
            informe.put("nombre", adoptante.getNombre() + " " + adoptante.getApellido1());
            informe.put("fechaDesde", FuncionesAuxiliares.formatearFecha(desde));
            informe.put("fechaHasta", FuncionesAuxiliares.formatearFecha(hasta));

            List<Map<String, Object>> registros = new ArrayList<>();

            System.out.println("\nAdoptante: " + adoptante.getNombre() + " " +
                    adoptante.getApellido1());
            System.out.println("Solicitudes encontradas: " + resultados.size());

            for (Adopcion a : resultados) {
                FuncionesAuxiliares.mostrarAdopcion(a, animalService);

                Map<String, Object> registro = new LinkedHashMap<>();
                registro.put("idAdopcion", a.getId().toString());
                registro.put("animalId", a.getAnimalId().toString());
                registro.put("fechaSolicitud", FuncionesAuxiliares.formatearFecha(a.getFechaSolicitud()));
                registro.put("fechaResolucion", FuncionesAuxiliares.formatearFecha(a.getFechaResolucion()));
                registro.put("estado", a.getEstado());
                registro.put("observaciones", a.getObservaciones());

                registros.add(registro);
            }

            informe.put("solicitudes", registros);
            informe.put("totalSolicitudes", resultados.size());

            Exportaciones.exportarInformeXML("HistoricoAdoptante.xml", informe);
            Exportaciones.exportarInformeJSON("HistoricoAdoptante.json", informe);

        } catch (Exception e) {
            System.out.println("❌ Error al consultar el histórico: " + e.getMessage());
        }
    }

    // Estadísticas generales del refugio durante un periodo
    public static void estadisticasRefugio(Scanner sc, AnimalService animalService,
                                           AdopcionService adopcionService) {

        try {
            System.out.println("\n===== ESTADÍSTICAS DEL REFUGIO =====");

            Date desde = FuncionesAuxiliares.leerFecha(sc, "Fecha inicial (dd/MM/yyyy): ");
            Date hasta = FuncionesAuxiliares.leerFecha(sc, "Fecha final (dd/MM/yyyy): ");

            if (hasta.before(desde)) {
                System.out.println("⚠️ La fecha final no puede ser anterior a la inicial.");
                return;
            }

            Calendar calendario = Calendar.getInstance();
            calendario.setTime(hasta);
            calendario.add(Calendar.DAY_OF_MONTH, 1);
            Date limite = calendario.getTime();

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

            // TODO : Repasar esto
            long animalesConSolicitudes = adopcionService.listar().stream()
                    .filter(adopcion -> adopcion.getFechaSolicitud() != null)
                    .filter(adopcion -> !adopcion.getFechaSolicitud().before(desde)
                            && adopcion.getFechaSolicitud().before(hastaExclusivo))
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

            System.out.println("\nPeriodo: " +
                    FuncionesAuxiliares.formatearFecha(desde) + " - " +
                    FuncionesAuxiliares.formatearFecha(hasta));
            System.out.println("Animales ingresados: " + ingresos.size());
            System.out.println("Adopciones aprobadas: " + aprobadas.size());
            System.out.println("Animales con solicitudes de adopción en el periodo: " + animalesConSolicitudes);

            System.out.println("\n===== ESPECIES MÁS FRECUENTES =====");

            especies.forEach((especie, cantidad) ->
                    System.out.println(especie + ": " + cantidad));

            Map<String, Object> informe = new LinkedHashMap<>();
            informe.put("fechaDesde", FuncionesAuxiliares.formatearFecha(desde));
            informe.put("fechaHasta", FuncionesAuxiliares.formatearFecha(hasta));
            informe.put("animalesIngresados", ingresos.size());
            informe.put("adopcionesAprobadas", aprobadas.size());
            informe.put("animalesReservados", animalesConSolicitudes);
            informe.put("especies", especies);

            Exportaciones.exportarInformeXML("EstadisticasRefugio.xml", informe);
            Exportaciones.exportarInformeJSON("EstadisticasRefugio.json", informe);

        } catch (Exception e) {
            System.out.println("❌ Error al calcular las estadísticas: " + e.getMessage());
        }
    }

    // Estadísticas de las solicitudes de adopción
    public static void estadisticasAdopciones(Scanner sc, AnimalService animalService,
                                              AdopcionService adopcionService) {

        try {
            System.out.println("\n===== ESTADÍSTICAS DE ADOPCIONES =====");

            Date desde = FuncionesAuxiliares.leerFecha(sc, "Fecha inicial (dd/MM/yyyy): ");
            Date hasta = FuncionesAuxiliares.leerFecha(sc, "Fecha final (dd/MM/yyyy): ");

            if (hasta.before(desde)) {
                System.out.println("⚠️ La fecha final no puede ser anterior a la inicial.");
                return;
            }

            Calendar calendario = Calendar.getInstance();
            calendario.setTime(hasta);
            calendario.add(Calendar.DAY_OF_MONTH, 1);
            Date limite = calendario.getTime();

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
                    ? 0
                    : aprobadas * 100.0 / resueltas.size();

            double porcentajeRechazadas = resueltas.isEmpty()
                    ? 0
                    : rechazadas * 100.0 / resueltas.size();

            long sumaDias = 0;
            int totalDias = 0;

            for (Adopcion a : resueltas) {

                if (!"aprobada".equalsIgnoreCase(a.getEstado())) {
                    continue;
                }

                Animal animal = animalService.buscarPorId(a.getAnimalId());

                if (animal != null && animal.getFechaIngreso() != null) {
                    long diferencia = a.getFechaResolucion().getTime()
                            - animal.getFechaIngreso().getTime();

                    sumaDias += diferencia / (1000L * 60 * 60 * 24);
                    totalDias++;
                }
            }

            double mediaDias = totalDias == 0 ? 0 : (double) sumaDias / totalDias;

            System.out.println("\nSolicitudes resueltas: " + resueltas.size());
            System.out.println("Aprobadas: " + aprobadas);
            System.out.printf("Porcentaje aprobadas: %.2f%%%n", porcentajeAprobadas);
            System.out.println("Rechazadas: " + rechazadas);
            System.out.printf("Porcentaje rechazadas: %.2f%%%n", porcentajeRechazadas);
            System.out.printf("Tiempo medio hasta la adopción: %.2f días%n", mediaDias);

            Map<String, Object> informe = new LinkedHashMap<>();
            informe.put("fechaDesde", FuncionesAuxiliares.formatearFecha(desde));
            informe.put("fechaHasta", FuncionesAuxiliares.formatearFecha(hasta));
            informe.put("solicitudesResueltas", resueltas.size());
            informe.put("aprobadas", aprobadas);
            informe.put("rechazadas", rechazadas);
            informe.put("porcentajeAprobadas", porcentajeAprobadas);
            informe.put("porcentajeRechazadas", porcentajeRechazadas);
            informe.put("tiempoMedioAdopcionDias", mediaDias);

            Exportaciones.exportarInformeXML("EstadisticasAdopciones.xml", informe);
            Exportaciones.exportarInformeJSON("EstadisticasAdopciones.json", informe);

        } catch (Exception e) {
            System.out.println("❌ Error al calcular las estadísticas: " + e.getMessage());
        }
    }
}