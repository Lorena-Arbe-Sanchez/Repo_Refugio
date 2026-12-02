package org.egibide.utils;

import org.bson.types.ObjectId;
import org.egibide.models.Adopcion;
import org.egibide.models.Adoptante;
import org.egibide.models.Animal;
import org.egibide.services.AdopcionService;
import org.egibide.services.AdoptanteService;
import org.egibide.services.AnimalService;

import java.text.ParseException;
import java.text.SimpleDateFormat;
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

            opcion = leerEntero(sc, "\nElige un criterio de búsqueda: ");

            try {

                List<Animal> resultados = new ArrayList<>();

                switch (opcion) {

                    case 1:
                        String nombre = leerTexto(sc, "Nombre: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getNombre(), nombre))
                                .collect(Collectors.toList());
                        break;

                    case 2:
                        String especie = leerTexto(sc, "Especie: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getEspecie(), especie))
                                .collect(Collectors.toList());
                        break;

                    case 3:
                        String raza = leerTexto(sc, "Raza: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getRaza(), raza))
                                .collect(Collectors.toList());
                        break;

                    case 4:
                        int edad = leerEdad(sc);
                        resultados = service.listar().stream()
                                .filter(a -> a.getEdad() != null && a.getEdad() == edad)
                                .collect(Collectors.toList());
                        break;

                    case 5:
                        System.out.println("Estados: disponible, reservado, adoptado, tratamiento");
                        String estado = leerTexto(sc, "Estado: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getEstado(), estado))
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
                        mostrarAnimal(animal);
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

            opcion = leerEntero(sc, "\nElige un criterio de búsqueda: ");

            try {

                List<Adoptante> resultados = new ArrayList<>();

                switch (opcion) {

                    case 1:
                        String dni = leerTexto(sc, "DNI/NIE: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getDni(), dni))
                                .collect(Collectors.toList());
                        break;

                    case 2:
                        String nombre = leerTexto(sc, "Nombre: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getNombre(), nombre))
                                .collect(Collectors.toList());
                        break;

                    case 3:
                        String apellido1 = leerTexto(sc, "Primer apellido: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getApellido1(), apellido1))
                                .collect(Collectors.toList());
                        break;

                    case 4:
                        String apellido2 = leerTexto(sc, "Segundo apellido: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getApellido2(), apellido2))
                                .collect(Collectors.toList());
                        break;

                    case 5:
                        String tipoAnimal = leerTexto(sc, "Tipo de animal preferido: ");
                        resultados = service.listar().stream()
                                .filter(a -> a.getPreferenciasAdopcion() != null
                                        && contiene(a.getPreferenciasAdopcion().getString("tipoAnimal"), tipoAnimal))
                                .collect(Collectors.toList());
                        break;

                    case 6:
                        String tamano = leerTexto(sc, "Tamaño preferido: ");
                        resultados = service.listar().stream()
                                .filter(a -> a.getPreferenciasAdopcion() != null
                                        && contiene(a.getPreferenciasAdopcion().getString("tamanoPreferido"), tamano))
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
                        mostrarAdoptante(adoptante);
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

            opcion = leerEntero(sc, "\nElige un criterio de búsqueda: ");

            try {

                List<Adopcion> resultados = new ArrayList<>();

                switch (opcion) {

                    case 1:
                        ObjectId animalId = leerObjectId(sc, "ID del animal: ");
                        resultados = service.listar().stream()
                                .filter(a -> animalId.equals(a.getAnimalId()))
                                .collect(Collectors.toList());
                        break;

                    case 2:
                        String dni = leerTexto(sc, "DNI/NIE del adoptante: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getDniAdoptante(), dni))
                                .collect(Collectors.toList());
                        break;

                    case 3:
                        Date fecha = leerFecha(sc, "Fecha de solicitud (dd/MM/yyyy): ");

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
                        String estado = leerTexto(sc, "Estado: ");
                        resultados = service.listar().stream()
                                .filter(a -> contiene(a.getEstado(), estado))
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
                        mostrarAdopcion(adopcion, animalService);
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

            String dni = leerDni(sc, "DNI del adoptante: ");
            Adoptante adoptante = adoptanteService.buscarPorDni(dni);

            if (adoptante == null) {
                System.out.println("⚠️ No existe ese adoptante.");
                return;
            }

            Date desde = leerFecha(sc, "Fecha inicial (dd/MM/yyyy): ");
            Date hasta = leerFecha(sc, "Fecha final (dd/MM/yyyy): ");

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
            informe.put("fechaDesde", formatearFecha(desde));
            informe.put("fechaHasta", formatearFecha(hasta));

            List<Map<String, Object>> registros = new ArrayList<>();

            System.out.println("\nAdoptante: " + adoptante.getNombre() + " " +
                    adoptante.getApellido1());
            System.out.println("Solicitudes encontradas: " + resultados.size());

            for (Adopcion a : resultados) {
                mostrarAdopcion(a, animalService);

                Map<String, Object> registro = new LinkedHashMap<>();
                registro.put("idAdopcion", a.getId().toString());
                registro.put("animalId", a.getAnimalId().toString());
                registro.put("fechaSolicitud", formatearFecha(a.getFechaSolicitud()));
                registro.put("fechaResolucion", formatearFecha(a.getFechaResolucion()));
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

            Date desde = leerFecha(sc, "Fecha inicial (dd/MM/yyyy): ");
            Date hasta = leerFecha(sc, "Fecha final (dd/MM/yyyy): ");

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

            long animalesReservados = animales.stream()
                    .filter(a -> "reservado".equalsIgnoreCase(a.getEstado()))
                    .count();

            Map<String, Long> especies = ingresos.stream()
                    .filter(a -> a.getEspecie() != null)
                    .collect(Collectors.groupingBy(
                            Animal::getEspecie,
                            TreeMap::new,
                            Collectors.counting()
                    ));

            System.out.println("\nPeriodo: " + desde + " - " + hasta);
            System.out.println("Animales ingresados: " + ingresos.size());
            System.out.println("Adopciones aprobadas: " + aprobadas.size());
            System.out.println("Animales reservados: " + animalesReservados);

            System.out.println("\n===== ESPECIES MÁS FRECUENTES =====");

            especies.forEach((especie, cantidad) ->
                    System.out.println(especie + ": " + cantidad));

            Map<String, Object> informe = new LinkedHashMap<>();
            informe.put("fechaDesde", formatearFecha(desde));
            informe.put("fechaHasta", formatearFecha(hasta));
            informe.put("animalesIngresados", ingresos.size());
            informe.put("adopcionesAprobadas", aprobadas.size());
            informe.put("animalesReservados", animalesReservados);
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

            Date desde = leerFecha(sc, "Fecha inicial (dd/MM/yyyy): ");
            Date hasta = leerFecha(sc, "Fecha final (dd/MM/yyyy): ");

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
            informe.put("fechaDesde", formatearFecha(desde));
            informe.put("fechaHasta", formatearFecha(hasta));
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

    // TODO : Como están tambn en el Main --> Ponerlas en un fichero independiente (y usarlas aquí y en el Main)

    private static void mostrarAnimal(Animal animal) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        System.out.println("ID: " + animal.getId());
        System.out.println("Nombre: " + animal.getNombre());
        System.out.println("Especie: " + animal.getEspecie());
        System.out.println("Raza: " + animal.getRaza());
        System.out.println("Edad: " + animal.getEdad());
        System.out.println("Sexo: " + animal.getSexo());
        System.out.println("Descripción: " + animal.getDescripcion());

        if (animal.getFechaIngreso() != null) {
            System.out.println("Fecha de ingreso: " +
                    formato.format(animal.getFechaIngreso()));
        }

        System.out.println("Estado: " + animal.getEstado());
        System.out.println("------------------------------");
    }

    private static void mostrarAdoptante(Adoptante adoptante) {

        System.out.println("DNI: " + adoptante.getDni());
        System.out.println("Nombre: " + adoptante.getNombre());
        System.out.println("Primer apellido: " + adoptante.getApellido1());
        System.out.println("Segundo apellido: " + adoptante.getApellido2());
        System.out.println("Teléfono: " + adoptante.getTelefono());
        System.out.println("Dirección: " + adoptante.getDireccion());
        System.out.println("Correo: " + adoptante.getEmail());

        if (adoptante.getFechaRegistro() != null) {
            System.out.println("Fecha de registro: " +
                    new SimpleDateFormat("dd/MM/yyyy").format(adoptante.getFechaRegistro()));
        }

        System.out.println("Preferencias: " + adoptante.getPreferenciasAdopcion());
        System.out.println("------------------------------");
    }

    private static void mostrarAdopcion(Adopcion adopcion, AnimalService animalService) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        System.out.println("ID de adopción: " + adopcion.getId());

        Animal animal = animalService.buscarPorId(adopcion.getAnimalId());

        if (animal != null) {
            System.out.println("=== DATOS DEL ANIMAL: ===");
            System.out.println("ID ~ Nombre ~ Especie ~ Raza");
            System.out.println(animal.getId() + " ~ " +
                    animal.getNombre() + " ~ " +
                    animal.getEspecie() + " ~ " +
                    animal.getRaza());
        } else {
            System.out.println("ID del animal: " + adopcion.getAnimalId());
        }

        System.out.println("DNI del adoptante: " + adopcion.getDniAdoptante());

        if (adopcion.getFechaSolicitud() != null) {
            System.out.println("Fecha de solicitud: " +
                    formato.format(adopcion.getFechaSolicitud()));
        }

        if (adopcion.getFechaResolucion() != null) {
            System.out.println("Fecha de resolución: " +
                    formato.format(adopcion.getFechaResolucion()));
        }

        System.out.println("Estado: " + adopcion.getEstado());
        System.out.println("Observaciones: " + adopcion.getObservaciones());
        System.out.println("------------------------------");
    }

    // TODO : Tambn están en el Main

    /*
    FUNCIONES AUXILIARES
     */

    // Leer un número entero
    private static int leerEntero(Scanner sc, String mensaje) {

        while (true) {

            System.out.print(mensaje);

            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("❌ Error: debes introducir un número entero válido.");
            }
        }
    }

    // Leer una edad igual o mayor que 0
    private static Integer leerEdad(Scanner sc) {

        while (true) {

            int edad = leerEntero(sc, "Edad: ");

            if (edad >= 0) {
                return edad;
            }

            System.out.println("❌ Error: la edad no puede ser negativa.");
        }
    }

    // Leer un texto obligatorio
    private static String leerTexto(Scanner sc, String mensaje) {

        while (true) {

            System.out.print(mensaje);

            String texto = sc.nextLine().trim();

            if (!texto.isEmpty()) {
                return texto;
            }

            System.out.println("❌ Error: este campo no puede estar vacío.");
        }
    }

    // Leer y validar un DNI
    private static String leerDni(Scanner sc, String mensaje) {

        while (true) {

            System.out.print(mensaje);
            String dni = sc.nextLine();

            try {
                return Validaciones.validarDni(dni);
            } catch (IllegalArgumentException e) {
                System.out.println("❌ " + e.getMessage());
            }
        }
    }

    // Leer un ObjectId válido de MongoDB
    private static ObjectId leerObjectId(Scanner sc, String mensaje) {

        while (true) {

            System.out.print(mensaje);

            String texto = sc.nextLine().trim();

            try {
                return new ObjectId(texto);
            } catch (IllegalArgumentException e) {
                System.out.println("❌ Error: introduce un ID de MongoDB válido.");
            }
        }
    }

    // Leer una fecha válida
    private static Date leerFecha(Scanner sc, String mensaje) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        formato.setLenient(false);

        while (true) {

            System.out.print(mensaje);

            String texto = sc.nextLine().trim();

            try {
                if (!texto.matches("\\d{2}/\\d{2}/\\d{4}")) {
                    System.out.println("❌ Error: introduce una fecha válida con formato 'dd/MM/yyyy'.");
                    continue;
                }

                Date fecha = formato.parse(texto);
                Validaciones.validarFecha(fecha, "La fecha");
                return fecha;
            } catch (ParseException | IllegalArgumentException e) {
                System.out.println("❌ " + e.getMessage());
            }
        }
    }

    // Comprobar si un texto contiene el criterio de búsqueda
    private static boolean contiene(String valor, String criterio) {

        if (criterio == null || criterio.isBlank()) {
            return true;
        }

        return valor != null &&
                valor.toLowerCase(Locale.ROOT)
                        .contains(criterio.toLowerCase(Locale.ROOT));
    }

    // Formatear fechas para los informes
    private static String formatearFecha(Date fecha) {

        if (fecha == null) {
            return null;
        }

        return new SimpleDateFormat("yyyy-MM-dd").format(fecha);
    }
}
