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
import org.egibide.utils.*;

import java.text.SimpleDateFormat;
import java.util.*;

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

                opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige una opción: ");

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

    // TODO : Intentar unificar esta función con la de "mostrarRefuio" ya q prácticamente sacan lo mismo a parte del color y tal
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

            opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige una opción: ");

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
                    Busquedas.busquedaAvanzadaAnimales(sc, animalService);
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
            FuncionesAuxiliares.mostrarAnimal(animal);
        }
    }

    private static void crearAnimal(Scanner sc, AnimalService animalService) {

        try {

            Animal animal = new Animal();

            System.out.println("\n===== ALTA DE ANIMAL =====");

            animal.setNombre(FuncionesAuxiliares.leerTexto(sc, "Nombre: "));
            animal.setEspecie(FuncionesAuxiliares.leerTexto(sc, "Especie: "));
            animal.setRaza(FuncionesAuxiliares.leerTexto(sc, "Raza: "));
            animal.setEdad(FuncionesAuxiliares.leerEdad(sc));
            animal.setSexo(FuncionesAuxiliares.leerSexo(sc));
            animal.setDescripcion(FuncionesAuxiliares.leerTexto(sc, "Descripción: "));
            animal.setFechaIngreso(FuncionesAuxiliares.leerFecha(sc, "Fecha de ingreso (dd/MM/yyyy): "));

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

            ObjectId id = FuncionesAuxiliares.leerObjectId(sc, "Introduce el ID del animal: ");

            Animal animal = animalService.buscarPorId(id);

            if (animal == null) {
                System.out.println("\n⚠️ No existe ningún animal con ese ID.");
                return;
            }

            System.out.println("\nIntroduce los nuevos datos (pulsa Enter para mantener el valor actual):");
            animal.setNombre(FuncionesAuxiliares.leerTextoActual(sc, "Nombre (" + animal.getNombre() + "): ", animal.getNombre()));
            animal.setEspecie(FuncionesAuxiliares.leerTextoActual(sc,
                    "Especie (" + animal.getEspecie() + "): ", animal.getEspecie()));
            animal.setRaza(FuncionesAuxiliares.leerTextoActual(sc, "Raza (" + animal.getRaza() + "): ", animal.getRaza()));
            animal.setEdad(FuncionesAuxiliares.leerEdadActual(sc, animal.getEdad()));
            animal.setSexo(FuncionesAuxiliares.leerSexoActual(sc, animal.getSexo()));
            animal.setDescripcion(FuncionesAuxiliares.leerTextoActual(sc,
                    "Descripción (" + animal.getDescripcion() + "): ", animal.getDescripcion()));
            animal.setFechaIngreso(FuncionesAuxiliares.leerFechaActual(sc, animal.getFechaIngreso()));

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

            ObjectId id = FuncionesAuxiliares.leerObjectId(sc, "Introduce el ID del animal: ");

            Animal animal = animalService.buscarPorId(id);

            if (animal == null) {
                System.out.println("\n⚠️ No existe ningún animal con ese ID.");
                return;
            }

            FuncionesAuxiliares.mostrarAnimal(animal);

            if (FuncionesAuxiliares.leerConfirmacion(sc, "\n¿Quieres dar de baja este animal? (s/n): ")) {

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

            opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige una opción: ");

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
                    Busquedas.busquedaAvanzadaAdoptantes(sc, adoptanteService);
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
            FuncionesAuxiliares.mostrarAdoptante(adoptante);
        }
    }

    private static void crearAdoptante(Scanner sc, AdoptanteService adoptanteService) {

        try {

            Adoptante adoptante = new Adoptante();

            System.out.println("\n===== REGISTRAR ADOPTANTE =====");

            adoptante.setDni(FuncionesAuxiliares.leerDni(sc, "DNI: "));
            adoptante.setNombre(FuncionesAuxiliares.leerTexto(sc, "Nombre: "));
            adoptante.setApellido1(FuncionesAuxiliares.leerTexto(sc, "Primer apellido: "));
            adoptante.setApellido2(FuncionesAuxiliares.leerTexto(sc, "Segundo apellido: "));
            adoptante.setTelefono(FuncionesAuxiliares.leerTelefono(sc));
            adoptante.setDireccion(FuncionesAuxiliares.leerTexto(sc, "Dirección: "));
            adoptante.setEmail(FuncionesAuxiliares.leerEmail(sc));

            String tipoAnimal = FuncionesAuxiliares.leerTexto(sc, "Tipo de animal preferido: ");
            String tamanoPreferido = FuncionesAuxiliares.leerTexto(sc, "Tamaño preferido: ");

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

            String dni = FuncionesAuxiliares.leerDni(sc, "Introduce el DNI del adoptante: ");

            Adoptante adoptante = adoptanteService.buscarPorDni(dni);

            if (adoptante == null) {
                System.out.println("\n⚠️ No existe ningún adoptante con ese DNI.");
                return;
            }

            System.out.println("\nIntroduce los nuevos datos (pulsa Enter para mantener el valor actual):");

            adoptante.setNombre(FuncionesAuxiliares.leerTextoActual(sc,
                    "Nombre (" + adoptante.getNombre() + "): ", adoptante.getNombre()));

            adoptante.setApellido1(FuncionesAuxiliares.leerTextoActual(sc,
                    "Primer apellido (" + adoptante.getApellido1() + "): ", adoptante.getApellido1()));

            adoptante.setApellido2(FuncionesAuxiliares.leerTextoActual(sc,
                    "Segundo apellido (" + adoptante.getApellido2() + "): ", adoptante.getApellido2()));

            adoptante.setTelefono(FuncionesAuxiliares.leerTelefonoActual(sc, adoptante.getTelefono()));

            adoptante.setDireccion(FuncionesAuxiliares.leerTextoActual(sc,
                    "Dirección (" + adoptante.getDireccion() + "): ", adoptante.getDireccion()));

            adoptante.setEmail(FuncionesAuxiliares.leerEmailActual(sc, adoptante.getEmail()));

            Document preferencias = adoptante.getPreferenciasAdopcion();

            String tipoAnimal = FuncionesAuxiliares.leerTextoActual(sc,
                    "Tipo de animal preferido (" + preferencias.getString("tipoAnimal") + "): ",
                    preferencias.getString("tipoAnimal"));

            String tamanoPreferido = FuncionesAuxiliares.leerTextoActual(sc,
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

            String dni = FuncionesAuxiliares.leerDni(sc, "Introduce el DNI del adoptante: ");

            Adoptante adoptante = adoptanteService.buscarPorDni(dni);

            if (adoptante == null) {
                System.out.println("\n⚠️ No existe ningún adoptante con ese DNI.");
                return;
            }

            FuncionesAuxiliares.mostrarAdoptante(adoptante);

            if (FuncionesAuxiliares.leerConfirmacion(sc, "\n¿Quieres dar de baja este adoptante? (s/n): ")) {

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

            opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige una opción: ");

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
                    Busquedas.busquedaAvanzadaAdopciones(sc, adopcionService, animalService);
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
            FuncionesAuxiliares.mostrarAdopcion(adopcion, animalService);
        }
    }

    private static void crearAdopcion(Scanner sc, AdopcionService adopcionService) {

        try {

            Adopcion adopcion = new Adopcion();

            System.out.println("\n===== NUEVA SOLICITUD DE ADOPCIÓN =====");

            adopcion.setAnimalId(FuncionesAuxiliares.leerObjectId(sc, "ID del animal: "));
            adopcion.setDniAdoptante(FuncionesAuxiliares.leerDni(sc, "DNI del adoptante: "));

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

    private static void aprobarAdopcion(Scanner sc, AdopcionService adopcionService, AnimalService animalService) {

        try {

            System.out.println("\n===== APROBAR SOLICITUD =====");

            ObjectId id = FuncionesAuxiliares.leerObjectId(sc, "ID de la adopción: ");

            Adopcion adopcion = adopcionService.buscarPorId(id);

            if (adopcion == null) {
                System.out.println("\n⚠️ No existe ninguna adopción con ese ID.");
                return;
            }

            FuncionesAuxiliares.mostrarAdopcion(adopcion, animalService);

            if (FuncionesAuxiliares.leerConfirmacion(sc, "\n¿Quieres aprobar esta solicitud? (s/n): ")) {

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

            ObjectId id = FuncionesAuxiliares.leerObjectId(sc, "ID de la adopción: ");

            Adopcion adopcion = adopcionService.buscarPorId(id);

            if (adopcion == null) {
                System.out.println("\n⚠️ No existe ninguna adopción con ese ID.");
                return;
            }

            FuncionesAuxiliares.mostrarAdopcion(adopcion, animalService);

            if (FuncionesAuxiliares.leerConfirmacion(sc, "\n¿Quieres rechazar esta solicitud? (s/n): ")) {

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

            ObjectId id = FuncionesAuxiliares.leerObjectId(sc, "ID de la adopción: ");

            Adopcion adopcion = adopcionService.buscarPorId(id);

            if (adopcion == null) {
                System.out.println("\n⚠️ No existe ninguna adopción con ese ID.");
                return;
            }

            FuncionesAuxiliares.mostrarAdopcion(adopcion, animalService);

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

            ObjectId id = FuncionesAuxiliares.leerObjectId(sc, "ID de la adopción: ");

            Adopcion adopcion = adopcionService.buscarPorId(id);

            if (adopcion == null) {
                System.out.println("\n⚠️ No existe ninguna adopción con ese ID.");
                return;
            }

            FuncionesAuxiliares.mostrarAdopcion(adopcion, animalService);

            if (FuncionesAuxiliares.leerConfirmacion(sc, "\n¿Quieres dar de baja esta solicitud? (s/n): ")) {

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

    // Menú del refugio
    private static void menuRefugio(Scanner sc, RefugioService refugioService) {

        int opcion;

        do {

            System.out.println("\n===== GESTIÓN DEL REFUGIO =====");
            System.out.println("1. Consultar datos del refugio");
            System.out.println("2. Modificar datos del refugio");
            System.out.println("0. ↩️ Volver al menú principal");

            opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige una opción: ");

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

            refugio.setNombre(FuncionesAuxiliares.leerTextoActual(sc,
                    "Nombre (" + refugio.getNombre() + "): ", refugio.getNombre()));

            refugio.setRazonSocial(FuncionesAuxiliares.leerTextoActual(sc,
                    "Razón social (" + refugio.getRazonSocial() + "): ", refugio.getRazonSocial()));

            refugio.setFechaApertura(FuncionesAuxiliares.leerFechaActual(sc, refugio.getFechaApertura()));

            refugio.setDireccion(FuncionesAuxiliares.leerTextoActual(sc,
                    "Dirección (" + refugio.getDireccion() + "): ", refugio.getDireccion()));

            refugio.setCif(FuncionesAuxiliares.leerCifActual(sc, refugio.getCif()));

            refugio.setTelefono(FuncionesAuxiliares.leerTelefonoActual(sc, refugio.getTelefono()));

            refugio.setCorreo(FuncionesAuxiliares.leerEmailActual(sc, refugio.getCorreo()));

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

            opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige una opción: ");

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

            opcion = FuncionesAuxiliares.leerEntero(sc, "\nElige una opción: ");

            switch (opcion) {
                case 1:
                    Busquedas.historicoAdoptante(sc, adoptanteService, adopcionService, animalService);
                    break;
                case 2:
                    Busquedas.estadisticasRefugio(sc, animalService, adopcionService);
                    break;
                case 3:
                    Busquedas.estadisticasAdopciones(sc, animalService, adopcionService);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("⚠️ Opción no válida.");
            }

        } while (opcion != 0);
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
}