package org.egibide.utils;

import org.bson.types.ObjectId;
import org.egibide.models.Adopcion;
import org.egibide.models.Adoptante;
import org.egibide.models.Animal;
import org.egibide.services.AnimalService;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Scanner;

public class FuncionesAuxiliares {

    public static void mostrarAnimal(Animal animal) {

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

    public static void mostrarAdoptante(Adoptante adoptante) {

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

    public static void mostrarAdopcion(Adopcion adopcion, AnimalService animalService) {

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

    // Leer un número entero
    public static int leerEntero(Scanner sc, String mensaje) {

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
    public static Integer leerEdad(Scanner sc) {

        while (true) {

            int edad = leerEntero(sc, "Edad: ");

            if (edad >= 0) {
                return edad;
            }

            System.out.println("❌ Error: la edad no puede ser negativa.");
        }
    }

    // Leer un texto obligatorio
    public static String leerTexto(Scanner sc, String mensaje) {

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
    public static String leerDni(Scanner sc, String mensaje) {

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
    public static String leerTelefono(Scanner sc) {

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
    public static String leerEmail(Scanner sc) {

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
    public static ObjectId leerObjectId(Scanner sc, String mensaje) {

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
    public static Date leerFecha(Scanner sc, String mensaje) {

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
    public static boolean leerConfirmacion(Scanner sc, String mensaje) {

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
    public static String leerSexo(Scanner sc) {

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
    public static String leerTextoActual(Scanner sc, String mensaje, String valorActual) {

        System.out.print(mensaje);

        String texto = sc.nextLine().trim();

        if (texto.isEmpty()) {
            return valorActual;
        }

        return texto;
    }

    public static Integer leerEdadActual(Scanner sc, Integer edadActual) {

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

    public static String leerSexoActual(Scanner sc, String sexoActual) {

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

    public static Date leerFechaActual(Scanner sc, Date fechaActual) {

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

    public static String leerTelefonoActual(Scanner sc, String telefonoActual) {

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

    public static String leerEmailActual(Scanner sc, String emailActual) {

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

    public static String leerCifActual(Scanner sc, String cifActual) {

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
    public static boolean contiene(String valor, String criterio) {

        if (criterio == null || criterio.isBlank()) {
            return true;
        }

        return valor != null &&
                valor.toLowerCase(Locale.ROOT)
                        .contains(criterio.toLowerCase(Locale.ROOT));
    }

    // Formatear fechas para los informes
    public static String formatearFecha(Date fecha) {

        if (fecha == null) {
            return null;
        }

        return new SimpleDateFormat("yyyy-MM-dd").format(fecha);
    }
}