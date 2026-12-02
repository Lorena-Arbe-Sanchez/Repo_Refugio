package org.egibide;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.egibide.models.Adopcion;
import org.egibide.models.Adoptante;
import org.egibide.models.Animal;
import org.egibide.models.Refugio;
import org.egibide.services.AdopcionService;
import org.egibide.services.AdoptanteService;
import org.egibide.services.AnimalService;
import org.egibide.services.RefugioService;
import org.egibide.utils.DatabaseConnection;
import org.egibide.utils.Exportaciones;
import org.egibide.utils.Metadatos;
import org.egibide.utils.Validaciones;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class Main {

    // Constantes para establecer colores a los mensajes por consola
    private static final String COLOR_AMARILLO = "\u001B[93m";
    private static final String COLOR_AZUL = "\u001B[94m";
    private static final String RESET_COLOR = "\u001B[0m";

    public static void main(String[] args) {

        DatabaseConnection conexion = null;

        try (Scanner sc = new Scanner(System.in)) {

            // Inicializar la conexión con MongoDB
            conexion = DatabaseConnection.getInstance();

            System.out.println(COLOR_AMARILLO + "🔌 Conexión con MongoDB establecida.");
            System.out.println("Base de datos: " +
                    conexion.getDatabase().getName());

            System.out.println("Colecciones:");

            for (String nombre : conexion.getDatabase().listCollectionNames()) {
                System.out.println("- " + nombre);
            }

            System.out.println("\n✅ Aplicación inicializada correctamente." + RESET_COLOR);

            AnimalService animalService = new AnimalService();
            AdoptanteService adoptanteService = new AdoptanteService();
            AdopcionService adopcionService = new AdopcionService();
            RefugioService refugioService = new RefugioService();

            mostrarDatosRefugio(refugioService);

            // Menú principal
            int opcion;

            do {

                System.out.println("\n===== MENÚ PRINCIPAL =====");
                System.out.println("1. Gestión de animales");
                System.out.println("2. Gestión de adoptantes");
                System.out.println("3. Gestión de adopciones");
                System.out.println("4. Gestión del refugio");
                System.out.println("5. Exportar datos a XML y JSON");
                System.out.println("6. Metadatos de MongoDB");
                System.out.println("7. Análisis y estadísticas");
                System.out.println("8. Ayuda");
                System.out.println("0. Salir");

                opcion = leerEntero(sc, "\nElige una opción: ");

                switch (opcion) {

                    case 1:
                        menuAnimales(sc, animalService);
                        break;

                    case 2:
                        menuAdoptantes(sc, adoptanteService);
                        break;

                    case 3:
                        menuAdopciones(sc, adopcionService, animalService);
                        break;

                    case 4:
                        menuRefugio(sc, refugioService);
                        break;

                    case 5:
                        menuExportaciones(sc);
                        break;

                    case 6:
                        Metadatos.mostrarMetadatos();
                        Metadatos.exportarMetadatos();
                        break;

                    case 7:
                        menuEstadisticas(sc, animalService, adoptanteService, adopcionService);
                        break;

                    case 8:
                        mostrarAyuda();
                        break;

                    case 0:
                        System.out.println("\n👋 ¡Hasta pronto!");
                        break;

                    default:
                        System.out.println("⚠️ Opción no válida.");
                }

            } while (opcion != 0);

        } catch (Exception e) {

            System.out.println("❌ Error en la aplicación: " + e.getMessage());

        } finally {

            // Cerrar la conexión con MongoDB
            if (conexion != null) {
                conexion.close();
                System.out.println(COLOR_AMARILLO + "Conexión con MongoDB cerrada." + RESET_COLOR);
            }
        }
    }

    private static void mostrarDatosRefugio(RefugioService refugioService) {

        System.out.println(COLOR_AZUL + "\n\n========== DATOS DEL REFUGIO ==========");

        try {
            Refugio refugio = refugioService.buscar();

            if (refugio == null) {
                System.out.println("⚠️ No hay datos del refugio registrados.");
                System.out.println("=======================================\n" + RESET_COLOR);
                return;
            }

            System.out.println("Nombre: " + refugio.getNombre());
            System.out.println("Razón social: " + refugio.getRazonSocial());
            System.out.println("Fecha de apertura: " +
                    new SimpleDateFormat("dd/MM/yyyy").format(refugio.getFechaApertura()));
            System.out.println("Dirección: " + refugio.getDireccion());
            System.out.println("CIF: " + refugio.getCif());
            System.out.println("Teléfono: " + refugio.getTelefono());
            System.out.println("Correo electrónico: " + refugio.getCorreo());

        } catch (Exception e) {
            System.out.println("❌ Error al consultar los datos del refugio: " + e.getMessage());
        }

        System.out.println("=======================================\n" + RESET_COLOR);
    }

    // Menú de animales
    private static void menuAnimales(Scanner sc, AnimalService animalService) {

        int opcion;

        do {

            System.out.println("\n===== GESTIÓN DE ANIMALES =====");
            System.out.println("1. Listar animales");
            System.out.println("2. Dar de alta un animal");
            System.out.println("3. Modificar un animal");
            System.out.println("4. Dar de baja un animal");
            System.out.println("5. Búsquedas avanzadas");
            System.out.println("0. ↩️ Volver al menú principal");

            opcion = leerEntero(sc, "\nElige una opción: ");

            switch (opcion) {

                case 1:
                    listarAnimales(animalService);
                    break;

                case 2:
                    crearAnimal(sc, animalService);
                    break;

                case 3:
                    modificarAnimal(sc, animalService);
                    break;

                case 4:
                    darDeBajaAnimal(sc, animalService);
                    break;

                case 5:
                    busquedaAvanzadaAnimales(sc, animalService);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("⚠️ Opción no válida.");
            }

        } while (opcion != 0);
    }

    private static void listarAnimales(AnimalService animalService) {

        List<Animal> animales = animalService.listar();

        if (animales.isEmpty()) {
            System.out.println("\n⚠️ No hay animales registrados.");
            return;
        }

        System.out.println("\n===== LISTADO DE ANIMALES =====");

        for (Animal animal : animales) {
            mostrarAnimal(animal);
        }
    }

    // TODO : En las funciones de crear (en la de "Crear solicitud de adopción" ya está implementado) hay q mostrar el ID del objeto recién creado para poder buscarlo luego
    private static void crearAnimal(Scanner sc, AnimalService animalService) {

        try {

            Animal animal = new Animal();

            System.out.println("\n===== ALTA DE ANIMAL =====");

            animal.setNombre(leerTexto(sc, "Nombre: "));
            animal.setEspecie(leerTexto(sc, "Especie: "));
            animal.setRaza(leerTexto(sc, "Raza: "));
            animal.setEdad(leerEdad(sc));
            animal.setSexo(leerSexo(sc));
            animal.setDescripcion(leerTexto(sc, "Descripción: "));
            animal.setFechaIngreso(leerFecha(sc, "Fecha de ingreso (dd/MM/yyyy): "));

            // El servicio asigna el estado disponible por defecto
            animal.setHistorialMedico(new java.util.ArrayList<>());

            animalService.crear(animal);

            System.out.println("\n✅ Animal registrado correctamente.");
            System.out.println("ID asignado: " + animal.getId());

        } catch (Exception e) {
            System.out.println("\n❌ Error. No se ha podido registrar el animal: " + e.getMessage());
        }
    }

    private static void modificarAnimal(Scanner sc, AnimalService animalService) {

        try {

            System.out.println("\n===== MODIFICAR ANIMAL =====");

            // TODO : Antes de pedir el ID, que saque un listado de los IDs con algunos datos
            if (!listarAnimalesParaSeleccion(animalService)) {
                return;
            }

            ObjectId id = leerObjectId(sc, "Introduce el ID del animal: ");

            Animal animal = animalService.buscarPorId(id);

            if (animal == null) {
                System.out.println("\n⚠️ No existe ningún animal con ese ID.");
                return;
            }

            System.out.println("\nIntroduce los nuevos datos (pulsa Enter para mantener el valor actual):");
            animal.setNombre(leerTextoActual(sc, "Nombre (" + animal.getNombre() + "): ", animal.getNombre()));
            animal.setEspecie(leerTextoActual(sc,
                    "Especie (" + animal.getEspecie() + "): ", animal.getEspecie()));
            animal.setRaza(leerTextoActual(sc, "Raza (" + animal.getRaza() + "): ", animal.getRaza()));
            animal.setEdad(leerEdadActual(sc, animal.getEdad()));
            animal.setSexo(leerSexoActual(sc, animal.getSexo()));
            animal.setDescripcion(leerTextoActual(sc,
                    "Descripción (" + animal.getDescripcion() + "): ", animal.getDescripcion()));
            animal.setFechaIngreso(leerFechaActual(sc, animal.getFechaIngreso()));

            if (animalService.actualizar(animal)) {
                System.out.println("\n✅ Animal modificado correctamente.");
            } else {
                System.out.println("\n⚠️ No se ha podido modificar el animal.");
            }

        } catch (Exception e) {
            System.out.println("\n❌ Error. No se ha podido modificar el animal: " + e.getMessage());
        }
    }

    // Mostrar los animales disponibles para seleccionar
    private static boolean listarAnimalesParaSeleccion(AnimalService animalService) {

        List<Animal> animales = animalService.listar();

        if (animales.isEmpty()) {
            System.out.println("\n⚠️ No hay animales registrados.");
            return false;
        }

        System.out.println("\n===== ANIMALES REGISTRADOS =====");

        System.out.println("ID ~ Nombre ~ Especie ~ Raza");
        System.out.println("------------------------------------------------------------");

        for (Animal animal : animales) {
            System.out.println(
                    animal.getId() + " ~ " +
                            animal.getNombre() + " ~ " +
                            animal.getEspecie() + " ~ " +
                            animal.getRaza()
            );
        }

        System.out.println("------------------------------------------------------------");
        return true;
    }

    private static void darDeBajaAnimal(Scanner sc, AnimalService animalService) {

        try {

            System.out.println("\n===== DAR DE BAJA UN ANIMAL =====");

            ObjectId id = leerObjectId(sc, "Introduce el ID del animal: ");

            Animal animal = animalService.buscarPorId(id);

            if (animal == null) {
                System.out.println("\n⚠️ No existe ningún animal con ese ID.");
                return;
            }

            mostrarAnimal(animal);

            if (leerConfirmacion(sc, "\n¿Quieres dar de baja este animal? (s/n): ")) {

                if (animalService.darDeBaja(id)) {
                    System.out.println("\n✅ Animal dado de baja correctamente.");
                } else {
                    System.out.println("\n⚠️ No se ha podido dar de baja el animal.");
                }

            } else {
                System.out.println("\nOperación cancelada.");
            }

        } catch (Exception e) {
            System.out.println("\n❌ Error. No se ha podido dar de baja el animal: " + e.getMessage());
        }
    }

    // Búsqueda avanzada de animales
    private static void busquedaAvanzadaAnimales(Scanner sc, AnimalService service) {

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

    private static void buscarAnimal(Scanner sc, AnimalService animalService) {

        try {

            System.out.println("\n===== BUSCAR ANIMAL =====");

            ObjectId id = leerObjectId(sc, "Introduce el ID del animal: ");

            Animal animal = animalService.buscarPorId(id);

            if (animal == null) {
                System.out.println("\n⚠️ No existe ningún animal con ese ID.");
            } else {
                mostrarAnimal(animal);
            }

        } catch (Exception e) {
            System.out.println("\n❌ Error. No se ha podido buscar el animal: " + e.getMessage());
        }
    }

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

    // Menú de adoptantes
    private static void menuAdoptantes(Scanner sc, AdoptanteService adoptanteService) {

        int opcion;

        do {

            System.out.println("\n===== GESTIÓN DE ADOPTANTES =====");
            System.out.println("1. Listar adoptantes");
            System.out.println("2. Registrar un adoptante");
            System.out.println("3. Modificar un adoptante");
            System.out.println("4. Dar de baja un adoptante");
            System.out.println("5. Búsquedas avanzadas");
            System.out.println("0. ↩️ Volver al menú principal");

            opcion = leerEntero(sc, "\nElige una opción: ");

            switch (opcion) {

                case 1:
                    listarAdoptantes(adoptanteService);
                    break;

                case 2:
                    crearAdoptante(sc, adoptanteService);
                    break;

                case 3:
                    modificarAdoptante(sc, adoptanteService);
                    break;

                case 4:
                    darDeBajaAdoptante(sc, adoptanteService);
                    break;

                case 5:
                    busquedaAvanzadaAdoptantes(sc, adoptanteService);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("⚠️ Opción no válida.");
            }

        } while (opcion != 0);
    }

    private static void listarAdoptantes(AdoptanteService adoptanteService) {

        List<Adoptante> adoptantes = adoptanteService.listar();

        if (adoptantes.isEmpty()) {
            System.out.println("\n⚠️ No hay adoptantes registrados.");
            return;
        }

        System.out.println("\n===== LISTADO DE ADOPTANTES =====");

        for (Adoptante adoptante : adoptantes) {
            mostrarAdoptante(adoptante);
        }
    }

    private static void crearAdoptante(Scanner sc, AdoptanteService adoptanteService) {

        try {

            Adoptante adoptante = new Adoptante();

            System.out.println("\n===== REGISTRAR ADOPTANTE =====");

            adoptante.setDni(leerDni(sc, "DNI: "));
            adoptante.setNombre(leerTexto(sc, "Nombre: "));
            adoptante.setApellido1(leerTexto(sc, "Primer apellido: "));
            adoptante.setApellido2(leerTexto(sc, "Segundo apellido: "));
            adoptante.setTelefono(leerTelefono(sc));
            adoptante.setDireccion(leerTexto(sc, "Dirección: "));
            adoptante.setEmail(leerEmail(sc));

            String tipoAnimal = leerTexto(sc, "Tipo de animal preferido: ");
            String tamanoPreferido = leerTexto(sc, "Tamaño preferido: ");

            Document preferencias = new Document()
                    .append("tipoAnimal", tipoAnimal)
                    .append("tamanoPreferido", tamanoPreferido);

            adoptante.setPreferenciasAdopcion(preferencias);

            adoptanteService.crear(adoptante);

            System.out.println("\n✅ Adoptante registrado correctamente.");
            System.out.println("DNI registrado: " + adoptante.getDni());
        } catch (Exception e) {
            System.out.println("\n❌ No se ha podido registrar el adoptante: " + e.getMessage());
        }
    }

    private static void modificarAdoptante(Scanner sc, AdoptanteService adoptanteService) {

        try {

            System.out.println("\n===== MODIFICAR ADOPTANTE =====");

            String dni = leerDni(sc, "Introduce el DNI del adoptante: ");

            Adoptante adoptante = adoptanteService.buscarPorDni(dni);

            if (adoptante == null) {
                System.out.println("\n⚠️ No existe ningún adoptante con ese DNI.");
                return;
            }

            System.out.println("\nIntroduce los nuevos datos (pulsa Enter para mantener el valor actual):");

            adoptante.setNombre(leerTextoActual(sc,
                    "Nombre (" + adoptante.getNombre() + "): ", adoptante.getNombre()));

            adoptante.setApellido1(leerTextoActual(sc,
                    "Primer apellido (" + adoptante.getApellido1() + "): ", adoptante.getApellido1()));

            adoptante.setApellido2(leerTextoActual(sc,
                    "Segundo apellido (" + adoptante.getApellido2() + "): ", adoptante.getApellido2()));

            adoptante.setTelefono(leerTelefonoActual(sc, adoptante.getTelefono()));

            adoptante.setDireccion(leerTextoActual(sc,
                    "Dirección (" + adoptante.getDireccion() + "): ", adoptante.getDireccion()));

            adoptante.setEmail(leerEmailActual(sc, adoptante.getEmail()));

            Document preferencias = adoptante.getPreferenciasAdopcion();

            String tipoAnimal = leerTextoActual(sc,
                    "Tipo de animal preferido (" + preferencias.getString("tipoAnimal") + "): ",
                    preferencias.getString("tipoAnimal"));

            String tamanoPreferido = leerTextoActual(sc,
                    "Tamaño preferido (" + preferencias.getString("tamanoPreferido") + "): ",
                    preferencias.getString("tamanoPreferido"));

            adoptante.setPreferenciasAdopcion(new Document()
                    .append("tipoAnimal", tipoAnimal)
                    .append("tamanoPreferido", tamanoPreferido));

            if (adoptanteService.actualizar(dni, adoptante)) {
                System.out.println("\n✅ Adoptante modificado correctamente.");
            } else {
                System.out.println("\n⚠️ No se ha podido modificar el adoptante.");
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se ha podido modificar el adoptante: " + e.getMessage());
        }
    }

    private static void darDeBajaAdoptante(Scanner sc, AdoptanteService adoptanteService) {

        try {

            System.out.println("\n===== DAR DE BAJA ADOPTANTE =====");

            String dni = leerDni(sc, "Introduce el DNI del adoptante: ");

            Adoptante adoptante = adoptanteService.buscarPorDni(dni);

            if (adoptante == null) {
                System.out.println("\n⚠️ No existe ningún adoptante con ese DNI.");
                return;
            }

            mostrarAdoptante(adoptante);

            if (leerConfirmacion(sc, "\n¿Quieres dar de baja este adoptante? (s/n): ")) {

                if (adoptanteService.darDeBaja(dni)) {
                    System.out.println("\n✅ Adoptante dado de baja correctamente.");
                } else {
                    System.out.println("\n⚠️ No se ha podido dar de baja el adoptante.");
                }

            } else {
                System.out.println("\nOperación cancelada.");
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se ha podido dar de baja el adoptante: " + e.getMessage());
        }
    }

    // Búsqueda avanzada de adoptantes
    private static void busquedaAvanzadaAdoptantes(Scanner sc, AdoptanteService service) {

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

    private static void buscarAdoptante(Scanner sc, AdoptanteService adoptanteService) {

        try {

            System.out.println("\n===== BUSCAR ADOPTANTE =====");

            String dni = leerDni(sc, "Introduce el DNI del adoptante: ");

            Adoptante adoptante = adoptanteService.buscarPorDni(dni);

            if (adoptante == null) {
                System.out.println("\n⚠️ No existe ningún adoptante con ese DNI.");
            } else {
                mostrarAdoptante(adoptante);
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se ha podido buscar el adoptante: " + e.getMessage());
        }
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

    // Menú de adopciones
    private static void menuAdopciones(Scanner sc, AdopcionService adopcionService, AnimalService animalService) {

        int opcion;

        do {

            System.out.println("\n===== GESTIÓN DE ADOPCIONES =====");
            System.out.println("1. Listar adopciones");
            System.out.println("2. Crear solicitud de adopción");
            System.out.println("3. Aprobar solicitud");
            System.out.println("4. Rechazar solicitud");
            System.out.println("5. Modificar observaciones");
            System.out.println("6. Dar de baja una solicitud rechazada");
            System.out.println("7. Búsquedas avanzadas");
            System.out.println("0. ↩️ Volver al menú principal");

            opcion = leerEntero(sc, "\nElige una opción: ");

            switch (opcion) {

                case 1:
                    listarAdopciones(adopcionService, animalService);
                    break;

                case 2:
                    crearAdopcion(sc, adopcionService);
                    break;

                case 3:
                    aprobarAdopcion(sc, adopcionService, animalService);
                    break;

                case 4:
                    rechazarAdopcion(sc, adopcionService, animalService);
                    break;

                case 5:
                    modificarObservacionesAdopcion(sc, adopcionService, animalService);
                    break;

                case 6:
                    darDeBajaAdopcion(sc, adopcionService, animalService);
                    break;

                case 7:
                    busquedaAvanzadaAdopciones(sc, adopcionService, animalService);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("⚠️ Opción no válida.");
            }

        } while (opcion != 0);
    }

    private static void listarAdopciones(AdopcionService adopcionService, AnimalService animalService) {

        List<Adopcion> adopciones = adopcionService.listar();

        if (adopciones.isEmpty()) {
            System.out.println("\n⚠️ No hay adopciones registradas.");
            return;
        }

        System.out.println("\n===== LISTADO DE ADOPCIONES =====");

        for (Adopcion adopcion : adopciones) {
            mostrarAdopcion(adopcion, animalService);
        }
    }

    private static void crearAdopcion(Scanner sc, AdopcionService adopcionService) {

        try {

            Adopcion adopcion = new Adopcion();

            System.out.println("\n===== NUEVA SOLICITUD DE ADOPCIÓN =====");

            adopcion.setAnimalId(leerObjectId(sc, "ID del animal: "));
            adopcion.setDniAdoptante(leerDni(sc, "DNI del adoptante: "));

            System.out.print("Observaciones: ");
            adopcion.setObservaciones(sc.nextLine().trim());

            adopcion.setSeguimiento(new ArrayList<>());

            adopcionService.crear(adopcion);

            System.out.println("\n✅ Solicitud registrada correctamente.");
            System.out.println("ID de la solicitud: " + adopcion.getId());
            System.out.println("Estado: pendiente.");

        } catch (Exception e) {
            System.out.println("\n❌ No se ha podido crear la solicitud: " + e.getMessage());
        }
    }

    private static void buscarAdopcion(Scanner sc, AdopcionService adopcionService, AnimalService animalService) {

        try {

            System.out.println("\n===== BUSCAR ADOPCIÓN =====");

            ObjectId id = leerObjectId(sc, "ID de la adopción: ");

            Adopcion adopcion = adopcionService.buscarPorId(id);

            if (adopcion == null) {
                System.out.println("\n⚠️ No existe ninguna adopción con ese ID.");
            } else {
                mostrarAdopcion(adopcion, animalService);
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se ha podido buscar la adopción: " + e.getMessage());
        }
    }

    private static void buscarAdopcionesPorAnimal(Scanner sc, AdopcionService adopcionService,
                                                  AnimalService animalService) {

        try {

            System.out.println("\n===== ADOPCIONES DE UN ANIMAL =====");

            ObjectId id = leerObjectId(sc, "ID del animal: ");

            List<Adopcion> adopciones = adopcionService.buscarPorAnimal(id);

            if (adopciones.isEmpty()) {
                System.out.println("\n⚠️ El animal no tiene solicitudes de adopción.");
                return;
            }

            for (Adopcion adopcion : adopciones) {
                mostrarAdopcion(adopcion, animalService);
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se han podido consultar las adopciones: " + e.getMessage());
        }
    }

    private static void buscarAdopcionesPorAdoptante(Scanner sc, AdopcionService adopcionService,
                                                     AnimalService animalService) {

        try {

            System.out.println("\n===== ADOPCIONES DE UN ADOPTANTE =====");

            String dni = leerDni(sc, "DNI del adoptante: ");

            List<Adopcion> adopciones = adopcionService.buscarPorAdoptante(dni);

            if (adopciones.isEmpty()) {
                System.out.println("\n⚠️ El adoptante no tiene solicitudes de adopción.");
                return;
            }

            for (Adopcion adopcion : adopciones) {
                mostrarAdopcion(adopcion, animalService);
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se han podido consultar las adopciones: " + e.getMessage());
        }
    }

    private static void aprobarAdopcion(Scanner sc, AdopcionService adopcionService, AnimalService animalService) {

        try {

            System.out.println("\n===== APROBAR SOLICITUD =====");

            ObjectId id = leerObjectId(sc, "ID de la adopción: ");

            Adopcion adopcion = adopcionService.buscarPorId(id);

            if (adopcion == null) {
                System.out.println("\n⚠️ No existe ninguna adopción con ese ID.");
                return;
            }

            mostrarAdopcion(adopcion, animalService);

            if (leerConfirmacion(sc, "\n¿Quieres aprobar esta solicitud? (s/n): ")) {

                if (adopcionService.aprobar(id)) {
                    System.out.println("\n✅ Solicitud aprobada correctamente.");
                    System.out.println("El animal pasa a estar adoptado.");
                    System.out.println("Las demás solicitudes pendientes se rechazan automáticamente.");
                } else {
                    System.out.println("\n⚠️ No se ha podido aprobar la solicitud.");
                }

            } else {
                System.out.println("\nOperación cancelada.");
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se ha podido aprobar la solicitud: " + e.getMessage());
        }
    }

    private static void rechazarAdopcion(Scanner sc, AdopcionService adopcionService, AnimalService animalService) {

        try {

            System.out.println("\n===== RECHAZAR SOLICITUD =====");

            ObjectId id = leerObjectId(sc, "ID de la adopción: ");

            Adopcion adopcion = adopcionService.buscarPorId(id);

            if (adopcion == null) {
                System.out.println("\n⚠️ No existe ninguna adopción con ese ID.");
                return;
            }

            mostrarAdopcion(adopcion, animalService);

            if (leerConfirmacion(sc, "\n¿Quieres rechazar esta solicitud? (s/n): ")) {

                if (adopcionService.rechazar(id)) {
                    System.out.println("\n✅ Solicitud rechazada correctamente.");
                    System.out.println("Si no quedan más solicitudes pendientes, el animal vuelve a estar disponible.");
                } else {
                    System.out.println("\n⚠️ No se ha podido rechazar la solicitud.");
                }

            } else {
                System.out.println("\nOperación cancelada.");
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se ha podido rechazar la solicitud: " + e.getMessage());
        }
    }

    private static void modificarObservacionesAdopcion(Scanner sc, AdopcionService adopcionService,
                                                       AnimalService animalService) {

        try {

            System.out.println("\n===== MODIFICAR OBSERVACIONES =====");

            ObjectId id = leerObjectId(sc, "ID de la adopción: ");

            Adopcion adopcion = adopcionService.buscarPorId(id);

            if (adopcion == null) {
                System.out.println("\n⚠️ No existe ninguna adopción con ese ID.");
                return;
            }

            mostrarAdopcion(adopcion, animalService);

            System.out.print("\nNuevas observaciones: ");
            adopcion.setObservaciones(sc.nextLine().trim());

            if (adopcionService.actualizar(adopcion)) {
                System.out.println("\n✅ Observaciones modificadas correctamente.");
            } else {
                System.out.println("\n⚠️ No se han podido modificar las observaciones.");
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se han podido modificar las observaciones: " + e.getMessage());
        }
    }

    private static void darDeBajaAdopcion(Scanner sc, AdopcionService adopcionService,
                                          AnimalService animalService) {

        try {

            System.out.println("\n===== DAR DE BAJA UNA ADOPCIÓN =====");

            ObjectId id = leerObjectId(sc, "ID de la adopción: ");

            Adopcion adopcion = adopcionService.buscarPorId(id);

            if (adopcion == null) {
                System.out.println("\n⚠️ No existe ninguna adopción con ese ID.");
                return;
            }

            mostrarAdopcion(adopcion, animalService);

            if (leerConfirmacion(sc, "\n¿Quieres dar de baja esta solicitud? (s/n): ")) {

                if (adopcionService.darDeBaja(id)) {
                    System.out.println("\n✅ Solicitud dada de baja correctamente.");
                } else {
                    System.out.println("\n⚠️ No se ha podido dar de baja la solicitud.");
                }

            } else {
                System.out.println("\nOperación cancelada.");
            }

        } catch (Exception e) {
            System.out.println("\n❌ No se ha podido dar de baja la solicitud: " + e.getMessage());
        }
    }

    // Búsqueda avanzada de adopciones
    private static void busquedaAvanzadaAdopciones(Scanner sc, AdopcionService service,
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

    // Menú del refugio
    private static void menuRefugio(Scanner sc, RefugioService refugioService) {

        int opcion;

        do {

            System.out.println("\n===== GESTIÓN DEL REFUGIO =====");
            System.out.println("1. Consultar datos del refugio");
            System.out.println("2. Modificar datos del refugio");
            System.out.println("0. ↩️ Volver al menú principal");

            opcion = leerEntero(sc, "\nElige una opción: ");

            switch (opcion) {

                case 1:
                    consultarRefugio(refugioService);
                    break;

                case 2:
                    modificarRefugio(sc, refugioService);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("⚠️ Opción no válida.");
            }

        } while (opcion != 0);
    }

    private static void consultarRefugio(RefugioService refugioService) {

        try {

            Refugio refugio = refugioService.buscar();

            if (refugio == null) {
                System.out.println("\n⚠️ No hay datos registrados del refugio.");
                return;
            }

            mostrarRefugio(refugio);

        } catch (Exception e) {
            System.out.println("\n❌ No se han podido consultar los datos: " + e.getMessage());
        }
    }

    private static void modificarRefugio(Scanner sc, RefugioService refugioService) {

        try {

            System.out.println("\n===== MODIFICAR DATOS DEL REFUGIO =====");

            Refugio refugio = refugioService.buscar();

            if (refugio == null) {
                System.out.println("\n⚠️ No hay datos del refugio que modificar.");
                return;
            }

            System.out.println("\nIntroduce los nuevos datos (pulsa Enter para mantener el valor actual):");

            refugio.setNombre(leerTextoActual(sc,
                    "Nombre (" + refugio.getNombre() + "): ", refugio.getNombre()));

            refugio.setRazonSocial(leerTextoActual(sc,
                    "Razón social (" + refugio.getRazonSocial() + "): ", refugio.getRazonSocial()));

            refugio.setFechaApertura(leerFechaActual(sc, refugio.getFechaApertura()));

            refugio.setDireccion(leerTextoActual(sc,
                    "Dirección (" + refugio.getDireccion() + "): ", refugio.getDireccion()));

            refugio.setCif(leerCifActual(sc, refugio.getCif()));

            refugio.setTelefono(leerTelefonoActual(sc, refugio.getTelefono()));

            refugio.setCorreo(leerEmailActual(sc, refugio.getCorreo()));

            refugioService.guardar(refugio);

            System.out.println("\n✅ Datos del refugio modificados correctamente.");

        } catch (Exception e) {
            System.out.println("\n❌ No se han podido modificar los datos: " + e.getMessage());
        }
    }

    private static void mostrarRefugio(Refugio refugio) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        System.out.println("\n===== DATOS DEL REFUGIO =====");
        System.out.println("ID: " + refugio.getId());
        System.out.println("Nombre: " + refugio.getNombre());
        System.out.println("Razón social: " + refugio.getRazonSocial());

        if (refugio.getFechaApertura() != null) {
            System.out.println("Fecha de apertura: " +
                    formato.format(refugio.getFechaApertura()));
        }

        System.out.println("Dirección: " + refugio.getDireccion());
        System.out.println("CIF: " + refugio.getCif());
        System.out.println("Teléfono: " + refugio.getTelefono());
        System.out.println("Correo: " + refugio.getCorreo());
        System.out.println("==============================");
    }

    // Menú de exportaciones
    private static void menuExportaciones(Scanner sc) {

        int opcion;

        do {

            System.out.println("\n\n===== EXPORTAR DATOS =====");
            System.out.println("1. Exportar animales a XML");
            System.out.println("2. Exportar animales a JSON");
            System.out.println("3. Exportar adoptantes a XML");
            System.out.println("4. Exportar adoptantes a JSON");
            System.out.println("5. Exportar adopciones a XML");
            System.out.println("6. Exportar adopciones a JSON");
            System.out.println("7. Exportar refugio a XML");
            System.out.println("8. Exportar refugio a JSON");
            System.out.println("9. Exportar todo a XML");
            System.out.println("10. Exportar todo a JSON");
            System.out.println("11. Exportar todo a XML y JSON");
            System.out.println("0. ↩️ Volver al menú principal");

            opcion = leerEntero(sc, "\nElige una opción: ");

            switch (opcion) {

                case 1:
                    Exportaciones.exportarAnimalesXML();
                    break;

                case 2:
                    Exportaciones.exportarAnimalesJSON();
                    break;

                case 3:
                    Exportaciones.exportarAdoptantesXML();
                    break;

                case 4:
                    Exportaciones.exportarAdoptantesJSON();
                    break;

                case 5:
                    Exportaciones.exportarAdopcionesXML();
                    break;

                case 6:
                    Exportaciones.exportarAdopcionesJSON();
                    break;

                case 7:
                    Exportaciones.exportarRefugioXML();
                    break;

                case 8:
                    Exportaciones.exportarRefugioJSON();
                    break;

                case 9:
                    Exportaciones.exportarTodoXML();
                    break;

                case 10:
                    Exportaciones.exportarTodoJSON();
                    break;

                case 11:
                    Exportaciones.exportarTodoXMLyJSON();
                    break;

                case 0:
                    break;

                default:
                    System.out.println("⚠️ Opción no válida.");
            }

        } while (opcion != 0);
    }

    private static void menuEstadisticas(Scanner sc, AnimalService animalService, AdoptanteService adoptanteService,
                                         AdopcionService adopcionService) {

        int opcion;

        do {
            System.out.println("\n===== ANÁLISIS Y ESTADÍSTICAS =====");
            System.out.println("1. Histórico de adoptante");
            System.out.println("2. Estadísticas del refugio");
            System.out.println("3. Estadísticas de adopciones");
            System.out.println("0. ↩️ Volver al menú principal");

            opcion = leerEntero(sc, "\nElige una opción: ");

            switch (opcion) {
                case 1:
                    historicoAdoptante(sc, adoptanteService, adopcionService, animalService);
                    break;
                case 2:
                    estadisticasRefugio(sc, animalService, adopcionService);
                    break;
                case 3:
                    estadisticasAdopciones(sc, animalService, adopcionService);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("⚠️ Opción no válida.");
            }

        } while (opcion != 0);
    }

    // Histórico de solicitudes de un adoptante durante un periodo
    private static void historicoAdoptante(Scanner sc, AdoptanteService adoptanteService,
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
    private static void estadisticasRefugio(Scanner sc, AnimalService animalService,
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
    private static void estadisticasAdopciones(Scanner sc, AnimalService animalService,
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

    // Mostrar ayuda
    private static void mostrarAyuda() {

        System.out.println("\n===== AYUDA =====");

        System.out.println("\n1. GESTIÓN DE ANIMALES");
        System.out.println("- Listar todos los animales");
        System.out.println("- Registrar nuevos animales");
        System.out.println("- Modificar los datos de un animal");
        System.out.println("- Dar de baja animales");
        System.out.println("- Realizar búsquedas avanzadas por nombre, especie, raza, edad y estado");

        System.out.println("\n2. GESTIÓN DE ADOPTANTES");
        System.out.println("- Listar todos los adoptantes");
        System.out.println("- Registrar nuevos adoptantes");
        System.out.println("- Modificar sus datos");
        System.out.println("- Dar de baja adoptantes");
        System.out.println("- Realizar búsquedas avanzadas por DNI, nombre, apellidos y preferencias");

        System.out.println("\n3. GESTIÓN DE ADOPCIONES");
        System.out.println("- Consultar solicitudes de adopción");
        System.out.println("- Crear nuevas solicitudes");
        System.out.println("- Aprobar o rechazar solicitudes pendientes");
        System.out.println("- Modificar observaciones y seguimiento");
        System.out.println("- Dar de baja solicitudes rechazadas");
        System.out.println("- Consultar solicitudes por animal, adoptante y otros criterios");

        System.out.println("\n4. GESTIÓN DEL REFUGIO");
        System.out.println("- Consultar los datos del refugio");
        System.out.println("- Modificar sus datos");

        System.out.println("\n5. EXPORTACIÓN DE DATOS");
        System.out.println("- Exportar animales, adoptantes, adopciones y refugio");
        System.out.println("- Generar archivos XML y JSON");
        System.out.println("- Exportar todos los datos");

        System.out.println("\n6. METADATOS MONGODB");
        System.out.println("- Consultar información de la base de datos");
        System.out.println("- Consultar colecciones y estructura de los documentos");

        System.out.println("\n7. ANÁLISIS Y ESTADÍSTICAS");
        System.out.println("- Consultar el histórico de solicitudes de un adoptante");
        System.out.println("- Consultar estadísticas generales del refugio");
        System.out.println("- Consultar estadísticas de adopciones");
        System.out.println("- Exportar informes en XML y JSON");

        System.out.println("\n0. SALIR");
        System.out.println("- Cerrar la aplicación y la conexión con MongoDB");

        System.out.println("\n================================");
    }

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

    // Leer y validar un teléfono
    private static String leerTelefono(Scanner sc) {

        while (true) {

            System.out.print("Teléfono: ");
            String telefono = sc.nextLine();

            try {
                return Validaciones.validarTelefono(telefono);
            } catch (IllegalArgumentException e) {
                System.out.println("❌ " + e.getMessage());
            }
        }
    }

    // Leer y validar un correo electrónico
    private static String leerEmail(Scanner sc) {

        while (true) {

            System.out.print("Correo electrónico: ");
            String email = sc.nextLine();

            try {
                return Validaciones.validarEmail(email);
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

    // Leer una confirmación (s/n)
    private static boolean leerConfirmacion(Scanner sc, String mensaje) {

        while (true) {

            System.out.print(mensaje);

            String respuesta = sc.nextLine().trim();

            if (respuesta.equalsIgnoreCase("s")) {
                return true;
            }

            if (respuesta.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println("❌ Error: responde 's' o 'n'.");
        }
    }

    // Leer y normalizar el sexo del animal
    private static String leerSexo(Scanner sc) {

        while (true) {

            System.out.print("Sexo (macho/hembra/desconocido): ");

            String sexo = sc.nextLine().trim();

            if (sexo.equalsIgnoreCase("macho")) {
                return "Macho";
            }

            if (sexo.equalsIgnoreCase("hembra")) {
                return "Hembra";
            }

            if (sexo.equalsIgnoreCase("desconocido")) {
                return "Desconocido";
            }

            System.out.println("❌ Error: introduce 'macho', 'hembra' o 'desconocido'.");
        }
    }

    // Leer un texto y mantener el valor actual si se pulsa Enter
    private static String leerTextoActual(Scanner sc, String mensaje, String valorActual) {

        System.out.print(mensaje);

        String texto = sc.nextLine().trim();

        if (texto.isEmpty()) {
            return valorActual;
        }

        return texto;
    }

    private static Integer leerEdadActual(Scanner sc, Integer edadActual) {

        while (true) {

            System.out.print("Edad (" + edadActual + "): ");

            String texto = sc.nextLine().trim();

            if (texto.isEmpty()) {
                return edadActual;
            }

            try {

                int edad = Integer.parseInt(texto);

                if (edad >= 0) {
                    return edad;
                }

                System.out.println("❌ Error: la edad no puede ser negativa.");

            } catch (NumberFormatException e) {
                System.out.println("❌ Error: debes introducir un número entero válido.");
            }
        }
    }

    private static String leerSexoActual(Scanner sc, String sexoActual) {

        while (true) {

            System.out.print("Sexo (" + sexoActual + ") (macho/hembra/desconocido): ");

            String sexo = sc.nextLine().trim();

            if (sexo.isEmpty()) {
                return sexoActual;
            }

            if (sexo.equalsIgnoreCase("macho")) {
                return "Macho";
            }

            if (sexo.equalsIgnoreCase("hembra")) {
                return "Hembra";
            }

            if (sexo.equalsIgnoreCase("desconocido")) {
                return "Desconocido";
            }

            System.out.println("❌ Error: introduce 'macho', 'hembra' o 'desconocido'.");
        }
    }

    private static Date leerFechaActual(Scanner sc, Date fechaActual) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        formato.setLenient(false);

        while (true) {

            System.out.print("Fecha de ingreso (" + formato.format(fechaActual) + "): ");

            String texto = sc.nextLine().trim();

            if (texto.isEmpty()) {
                return fechaActual;
            }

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

    private static String leerTelefonoActual(Scanner sc, String telefonoActual) {

        while (true) {

            System.out.print("Teléfono (" + telefonoActual + "): ");
            String telefono = sc.nextLine().trim();

            if (telefono.isEmpty()) {
                return telefonoActual;
            }

            try {
                return Validaciones.validarTelefono(telefono);
            } catch (IllegalArgumentException e) {
                System.out.println("❌ " + e.getMessage());
            }
        }
    }

    private static String leerEmailActual(Scanner sc, String emailActual) {

        while (true) {

            System.out.print("Correo electrónico (" + emailActual + "): ");
            String email = sc.nextLine().trim();

            if (email.isEmpty()) {
                return emailActual;
            }

            try {
                return Validaciones.validarEmail(email);
            } catch (IllegalArgumentException e) {
                System.out.println("❌ " + e.getMessage());
            }
        }
    }

    private static String leerCifActual(Scanner sc, String cifActual) {

        while (true) {

            System.out.print("CIF (" + cifActual + "): ");
            String cif = sc.nextLine().trim();

            if (cif.isEmpty()) {
                return cifActual;
            }

            try {
                return Validaciones.validarCif(cif);
            } catch (IllegalArgumentException e) {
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

    // Leer un criterio opcional
    private static String leerOpcional(Scanner sc, String mensaje) {

        System.out.print(mensaje);
        return sc.nextLine().trim();
    }

    // Formatear fechas para los informes
    private static String formatearFecha(Date fecha) {

        if (fecha == null) {
            return null;
        }

        return new SimpleDateFormat("yyyy-MM-dd").format(fecha);
    }
}