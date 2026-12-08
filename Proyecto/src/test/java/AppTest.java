import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.egibide.dao.AdopcionDao;
import org.egibide.dao.AdoptanteDao;
import org.egibide.dao.AnimalDao;
import org.egibide.dao.RefugioDao;
import org.egibide.models.Adopcion;
import org.egibide.models.Adoptante;
import org.egibide.models.Animal;
import org.egibide.models.Refugio;
import org.egibide.services.AdopcionService;
import org.egibide.services.AdoptanteService;
import org.egibide.services.AnimalService;
import org.egibide.services.RefugioService;
import org.egibide.utils.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

import static com.mongodb.client.model.Filters.*;
import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    // Prefijo utilizado para identificar los registros creados durante las pruebas
    private static final String PREFIJO = "TEST_";

    // DNI válidos reservados para las pruebas, evitando utilizar los de los datos iniciales
    private static final List<String> TEST_DNIS = List.of(
            "11111111H",
            "22222222J",
            "33333333P",
            "44444444A",
            "55555555K",
            "66666666Q",
            "77777777B",
            "88888888Y"
    );

    // DAO utilizados para acceder a las colecciones
    private AnimalDao animalDao;
    private AdoptanteDao adoptanteDao;
    private AdopcionDao adopcionDao;
    private RefugioDao refugioDao;

    // Datos originales del refugio para restaurarlos después de cada prueba
    private Refugio refugioAnterior;

    // Base de datos utilizada durante las pruebas
    private MongoDatabase database;

    // ------------------------------------------
    // CONFIGURACIÓN Y LIMPIEZA DE LAS PRUEBAS
    // ------------------------------------------

    /**
     * Inicializa la conexión con MongoDB y los DAO antes de cada prueba
     */
    @BeforeEach
    public void setUp() {

        DatabaseConnection conexion = DatabaseConnection.getInstance();

        database = conexion.getDatabase();

        // Inicializar los DAO
        animalDao = new AnimalDao();
        adoptanteDao = new AdoptanteDao();
        adopcionDao = new AdopcionDao();
        refugioDao = new RefugioDao();

        refugioAnterior = refugioDao.buscar();
    }

    /**
     * Elimina los datos generados durante las pruebas y restaura el estado
     * original del refugio después de cada prueba
     */
    @AfterEach
    public void tearDown() {

        MongoCollection<Document> animales = database.getCollection("animales");
        MongoCollection<Document> adopciones = database.getCollection("adopciones");
        MongoCollection<Document> adoptantes = database.getCollection("adoptantes");

        // Recuperar los IDs de los animales de prueba
        List<ObjectId> idsAnimales = animales.find(
                        regex("nombre", "^" + PREFIJO)
                ).map(documento -> documento.getObjectId("_id"))
                .into(new ArrayList<>());

        // Eliminar primero las adopciones relacionadas con las pruebas
        adopciones.deleteMany(or(
                in("dniAdoptante", TEST_DNIS),
                in("animalId", idsAnimales)
        ));

        // Eliminar los animales de prueba
        animales.deleteMany(regex("nombre", "^" + PREFIJO));

        // Eliminar los adoptantes de prueba
        adoptantes.deleteMany(and(
                in("_id", TEST_DNIS),
                regex("email", "^test_")
        ));

        // Restaurar los datos anteriores del refugio
        if (refugioAnterior != null) {
            refugioDao.guardar(refugioAnterior);
        } else {
            database.getCollection("refugio").deleteOne(eq("_id", "1"));
        }
    }

    // ------------------------------------------
    // PRUEBAS DE CONEXIÓN Y COLECCIONES
    // ------------------------------------------

    /**
     * Comprueba la conexión con MongoDB
     */
    @Test
    public void testConexion() {

        DatabaseConnection conexion = DatabaseConnection.getInstance();

        assertNotNull(conexion);
        assertNotNull(conexion.getDatabase());
        assertEquals("bd_refugio", conexion.getDatabase().getName());
    }

    /**
     * Comprueba que existen las colecciones necesarias
     */
    @Test
    public void testColecciones() {

        List<String> colecciones = database.listCollectionNames()
                .into(new ArrayList<>());

        assertTrue(colecciones.contains("animales"));
        assertTrue(colecciones.contains("adopciones"));
        assertTrue(colecciones.contains("adoptantes"));
        assertTrue(colecciones.contains("refugio"));
    }

    /**
     * Comprueba que se puede consultar la base de datos
     */
    @Test
    public void testConsultaBaseDatos() {

        assertDoesNotThrow(() ->
                database.listCollectionNames().first()
        );
    }

    // ------------------------------------------
    // PRUEBAS DE ANIMALES
    // ------------------------------------------

    @Test
    public void testCRUDAnimalDao() {

        Animal animal = crearAnimal("TEST_DAO_ANIMAL");

        animalDao.insertar(animal);

        assertNotNull(animal.getId());

        Animal encontrado = animalDao.buscarPorId(animal.getId());

        assertNotNull(encontrado);
        assertEquals(animal.getNombre(), encontrado.getNombre());

        encontrado.setDescripcion("Descripción modificada");

        assertTrue(animalDao.actualizar(encontrado));

        assertEquals(
                "Descripción modificada",
                animalDao.buscarPorId(animal.getId()).getDescripcion()
        );

        assertTrue(animalDao.listar().stream()
                .anyMatch(a -> a.getId().equals(animal.getId())));

        assertTrue(animalDao.darDeBaja(animal.getId()));

        assertNull(animalDao.buscarPorId(animal.getId()));

        assertFalse(animalDao.darDeBaja(animal.getId()));
    }

    @Test
    public void testAnimalService() {

        AnimalService servicio = new AnimalService();

        Animal animal = crearAnimal("TEST_SERVICE_ANIMAL");

        animal.setEstado(null);

        servicio.crear(animal);

        assertNotNull(animal.getId());
        assertEquals("disponible", animal.getEstado());

        Animal encontrado = servicio.buscarPorId(animal.getId());

        assertNotNull(encontrado);

        encontrado.setDescripcion("Animal actualizado");
        encontrado.setEstado("adoptado");

        assertTrue(servicio.actualizar(encontrado));

        Animal actualizado = servicio.buscarPorId(animal.getId());

        assertEquals("Animal actualizado", actualizado.getDescripcion());

        // La actualización normal no debe modificar el estado
        assertEquals("disponible", actualizado.getEstado());

        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(crearAnimalConSexo("TEST_SEXO_INVALIDO", "otro"))
        );
    }

    @Test
    public void testBajaAnimalConSolicitudesPendientes() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_BAJA_ANIMAL");
        animalService.crear(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(0));
        adoptanteService.crear(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);
        adopcionService.crear(adopcion);

        assertTrue(animalService.darDeBaja(animal.getId()));

        assertNull(animalService.buscarPorId(animal.getId()));

        Adopcion solicitud = adopcionService.buscarPorId(adopcion.getId());

        assertNotNull(solicitud);
        assertEquals("rechazada", solicitud.getEstado());
        assertNotNull(solicitud.getFechaResolucion());
    }

    @Test
    public void testValidacionesAnimal() {

        AnimalService servicio = new AnimalService();

        Animal sinNombre = crearAnimal("TEST_SIN_NOMBRE");
        sinNombre.setNombre("");

        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(sinNombre)
        );

        Animal edadNegativa = crearAnimal("TEST_EDAD_NEGATIVA");
        edadNegativa.setEdad(-1);

        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(edadNegativa)
        );

        Animal sexoIncorrecto = crearAnimalConSexo(
                "TEST_SEXO_INCORRECTO", "otro"
        );

        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(sexoIncorrecto)
        );
    }

    @Test
    public void testBajaAnimalConAdopcionAprobada() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_ANIMAL_ADOPTADO");
        animalService.crear(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(6));
        adoptanteService.crear(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);
        adopcionService.crear(adopcion);

        assertTrue(adopcionService.aprobar(adopcion.getId()));

        // No se debe poder dar de baja un animal adoptado
        assertThrows(IllegalArgumentException.class, () ->
                animalService.darDeBaja(animal.getId())
        );

        assertNotNull(animalService.buscarPorId(animal.getId()));

        assertEquals(
                "adoptado",
                animalService.buscarPorId(animal.getId()).getEstado()
        );
    }

    // ------------------------------------------
    // PRUEBAS DE ADOPTANTES
    // ------------------------------------------

    @Test
    public void testCRUDAdoptanteDao() {

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(0));

        adoptanteDao.insertar(adoptante);

        Adoptante encontrado = adoptanteDao.buscarPorDni(adoptante.getDni());

        assertNotNull(encontrado);
        assertEquals(adoptante.getNombre(), encontrado.getNombre());

        encontrado.setNombre("Nombre modificado");

        assertTrue(adoptanteDao.actualizar(encontrado));

        assertEquals(
                "Nombre modificado",
                adoptanteDao.buscarPorDni(adoptante.getDni()).getNombre()
        );

        assertTrue(adoptanteDao.listar().stream()
                .anyMatch(a -> a.getDni().equals(adoptante.getDni())));

        assertTrue(adoptanteDao.darDeBaja(adoptante.getDni()));

        assertFalse(adoptanteDao.listar().stream()
                .anyMatch(a -> a.getDni().equals(adoptante.getDni())));
    }

    @Test
    public void testAdoptanteService() {

        AdoptanteService servicio = new AdoptanteService();

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(1));

        servicio.crear(adoptante);

        assertNotNull(adoptante.getFechaRegistro());

        Adoptante encontrado = servicio.buscarPorDni(adoptante.getDni());

        assertNotNull(encontrado);

        encontrado.setNombre("Nombre actualizado");

        assertTrue(servicio.actualizar(adoptante.getDni(), encontrado));

        assertEquals(
                "Nombre actualizado",
                servicio.buscarPorDni(adoptante.getDni()).getNombre()
        );

        // No se debe poder modificar el DNI
        Adoptante modificado = crearAdoptante(TEST_DNIS.get(2));

        assertThrows(IllegalArgumentException.class, () ->
                servicio.actualizar(adoptante.getDni(), modificado)
        );

        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(crearAdoptanteConDniInvalido())
        );

        assertTrue(servicio.darDeBaja(adoptante.getDni()));

        assertNull(servicio.buscarPorDni(adoptante.getDni()));
    }

    @Test
    public void testBajaAdoptanteConSolicitudPendiente() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_ADOPTANTE_PENDIENTE");
        animalService.crear(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(3));
        adoptanteService.crear(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);
        adopcionService.crear(adopcion);

        assertThrows(IllegalArgumentException.class, () ->
                adoptanteService.darDeBaja(adoptante.getDni())
        );
    }

    @Test
    public void testValidacionesYDuplicadoAdoptante() {

        AdoptanteService servicio = new AdoptanteService();

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(6));

        servicio.crear(adoptante);

        // No permitir DNI duplicado
        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(crearAdoptante(TEST_DNIS.get(6)))
        );

        // No permitir teléfonos incorrectos
        Adoptante telefonoIncorrecto = crearAdoptante(TEST_DNIS.get(7));
        telefonoIncorrecto.setTelefono("123456789");

        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(telefonoIncorrecto)
        );

        // No permitir correos incorrectos
        Adoptante correoIncorrecto = crearAdoptante(TEST_DNIS.get(7));
        correoIncorrecto.setEmail("correo-invalido");

        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(correoIncorrecto)
        );
    }

    // ------------------------------------------
    // PRUEBAS DE ADOPCIONES
    // ------------------------------------------

    @Test
    public void testCRUDAdopcionDaoYBusquedas() {

        Animal animal = crearAnimal("TEST_ADOPCION_DAO");
        animalDao.insertar(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(4));
        adoptanteDao.insertar(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);

        adopcionDao.insertar(adopcion);

        assertNotNull(adopcion.getId());

        assertNotNull(adopcionDao.buscarPorId(adopcion.getId()));

        assertEquals(1, adopcionDao.buscarPorAnimal(animal.getId()).size());

        assertEquals(1, adopcionDao.buscarPorAdoptante(adoptante.getDni()).size());

        adopcion.setObservaciones("Observaciones modificadas");

        assertTrue(adopcionDao.actualizar(adopcion));

        assertEquals(
                "Observaciones modificadas",
                adopcionDao.buscarPorId(adopcion.getId()).getObservaciones()
        );

        assertTrue(adopcionDao.darDeBaja(adopcion.getId()));

        assertNull(adopcionDao.buscarPorId(adopcion.getId()));
    }

    @Test
    public void testCrearAdopcionReservaAnimal() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_RESERVA");
        animalService.crear(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(5));
        adoptanteService.crear(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);

        adopcionService.crear(adopcion);

        assertNotNull(adopcion.getId());
        assertEquals("pendiente", adopcion.getEstado());
        assertNotNull(adopcion.getFechaSolicitud());
        assertNull(adopcion.getFechaResolucion());

        assertEquals(
                "reservado",
                animalService.buscarPorId(animal.getId()).getEstado()
        );

        // No permitir solicitudes pendientes duplicadas
        Adopcion duplicada = crearAdopcion(animal, adoptante);

        assertThrows(IllegalArgumentException.class, () ->
                adopcionService.crear(duplicada)
        );
    }

    @Test
    public void testAprobarAdopcionYRechazarLasDemas() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_APROBAR");
        animalService.crear(animal);

        Adoptante adoptante1 = crearAdoptante(TEST_DNIS.get(0));
        Adoptante adoptante2 = crearAdoptante(TEST_DNIS.get(1));

        adoptanteService.crear(adoptante1);
        adoptanteService.crear(adoptante2);

        Adopcion adopcion1 = crearAdopcion(animal, adoptante1);
        Adopcion adopcion2 = crearAdopcion(animal, adoptante2);

        adopcionService.crear(adopcion1);
        adopcionService.crear(adopcion2);

        assertTrue(adopcionService.aprobar(adopcion1.getId()));

        assertEquals(
                "aprobada",
                adopcionService.buscarPorId(adopcion1.getId()).getEstado()
        );

        Adopcion segunda = adopcionService.buscarPorId(adopcion2.getId());

        assertEquals("rechazada", segunda.getEstado());
        assertNotNull(segunda.getFechaResolucion());

        assertEquals(
                "adoptado",
                animalService.buscarPorId(animal.getId()).getEstado()
        );

        // No se puede aprobar una solicitud ya resuelta
        assertThrows(IllegalArgumentException.class, () ->
                adopcionService.aprobar(adopcion2.getId())
        );
    }

    @Test
    public void testRechazarUltimaSolicitudLiberaAnimal() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_RECHAZAR");
        animalService.crear(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(2));
        adoptanteService.crear(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);
        adopcionService.crear(adopcion);

        assertTrue(adopcionService.rechazar(adopcion.getId()));

        Adopcion rechazada = adopcionService.buscarPorId(adopcion.getId());

        assertEquals("rechazada", rechazada.getEstado());
        assertNotNull(rechazada.getFechaResolucion());

        assertEquals(
                "disponible",
                animalService.buscarPorId(animal.getId()).getEstado()
        );
    }

    @Test
    public void testIntegridadReferencial() {

        AdopcionService servicio = new AdopcionService();

        Adopcion sinAnimal = new Adopcion();
        sinAnimal.setDniAdoptante(TEST_DNIS.get(0));

        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(sinAnimal)
        );

        Adopcion animalInexistente = new Adopcion();
        animalInexistente.setAnimalId(new ObjectId());
        animalInexistente.setDniAdoptante(TEST_DNIS.get(0));

        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(animalInexistente)
        );
    }

    @Test
    public void testRechazarSolicitudMantieneReserva() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_DOS_SOLICITUDES");
        animalService.crear(animal);

        Adoptante adoptante1 = crearAdoptante(TEST_DNIS.get(6));
        Adoptante adoptante2 = crearAdoptante(TEST_DNIS.get(7));

        adoptanteService.crear(adoptante1);
        adoptanteService.crear(adoptante2);

        Adopcion adopcion1 = crearAdopcion(animal, adoptante1);
        Adopcion adopcion2 = crearAdopcion(animal, adoptante2);

        adopcionService.crear(adopcion1);
        adopcionService.crear(adopcion2);

        // Rechazar la primera solicitud
        assertTrue(adopcionService.rechazar(adopcion1.getId()));

        // El animal debe seguir reservado
        assertEquals(
                "reservado",
                animalService.buscarPorId(animal.getId()).getEstado()
        );

        // Rechazar la segunda solicitud
        assertTrue(adopcionService.rechazar(adopcion2.getId()));

        // Ahora el animal debe volver a estar disponible
        assertEquals(
                "disponible",
                animalService.buscarPorId(animal.getId()).getEstado()
        );
    }

    @Test
    public void testBajaAdopcionSegunEstado() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_BAJA_ADOPCION");
        animalService.crear(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(6));
        adoptanteService.crear(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);
        adopcionService.crear(adopcion);

        // No se puede eliminar una solicitud pendiente
        assertThrows(IllegalArgumentException.class, () ->
                adopcionService.darDeBaja(adopcion.getId())
        );

        // Primero hay que rechazarla
        assertTrue(adopcionService.rechazar(adopcion.getId()));

        // Ahora sí se puede dar de baja
        assertTrue(adopcionService.darDeBaja(adopcion.getId()));

        assertNull(adopcionService.buscarPorId(adopcion.getId()));
    }

    // ------------------------------------------
    // PRUEBAS DEL REFUGIO
    // ------------------------------------------

    @Test
    public void testCRUDRefugio() {

        RefugioService servicio = new RefugioService();

        Refugio refugio = crearRefugio();

        servicio.guardar(refugio);

        Refugio encontrado = servicio.buscar();

        assertNotNull(encontrado);
        assertEquals("TEST_Refugio", encontrado.getNombre());
        assertEquals("A58818501", encontrado.getCif());

        encontrado.setNombre("TEST_Refugio_Modificado");

        servicio.guardar(encontrado);

        assertEquals(
                "TEST_Refugio_Modificado",
                servicio.buscar().getNombre()
        );

        assertThrows(IllegalArgumentException.class, () ->
                servicio.guardar(null)
        );
    }

    @Test
    public void testValidacionesRefugio() {

        RefugioService servicio = new RefugioService();

        Refugio cifIncorrecto = crearRefugio();
        cifIncorrecto.setCif("A58818502");

        assertThrows(IllegalArgumentException.class, () ->
                servicio.guardar(cifIncorrecto)
        );

        Refugio correoIncorrecto = crearRefugio();
        correoIncorrecto.setCorreo("correo-invalido");

        assertThrows(IllegalArgumentException.class, () ->
                servicio.guardar(correoIncorrecto)
        );
    }

    // ------------------------------------------
    // PRUEBAS DE VALIDACIONES
    // ------------------------------------------

    @Test
    public void testValidaciones() {

        assertEquals(
                "12345678Z",
                Validaciones.validarDni("12345678z")
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarDni("12345678A")
        );

        assertEquals(
                "612345678",
                Validaciones.validarTelefono("612345678")
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarTelefono("123456789")
        );

        assertEquals(
                "test@email.com",
                Validaciones.validarEmail("TEST@EMAIL.COM")
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarEmail("correo-invalido")
        );

        assertEquals(
                "A58818501",
                Validaciones.validarCif("a58818501")
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarCif("A58818502")
        );
    }

    @Test
    public void testValidacionesAdicionales() {

        // DNI
        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarDni(null)
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarDni(" ")
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarDni("1234567Z")
        );

        assertEquals("12345678Z",
                Validaciones.validarDni(" 12345678z "));

        // Teléfono
        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarTelefono(null)
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarTelefono("512345678")
        );

        assertEquals("+34612345678",
                Validaciones.validarTelefono("+34612345678"));

        assertEquals("612345678",
                Validaciones.validarTelefono("612 345 678"));

        // Email
        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarEmail(null)
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarEmail("usuario@")
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarEmail("a".repeat(250) + "@email.com")
        );

        assertEquals("test@email.com",
                Validaciones.validarEmail(" TEST@EMAIL.COM "));

        // CIF
        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarCif(null)
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarCif("123456789")
        );

        // Fechas
        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarFecha(null, "Fecha")
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarFecha(
                        new Date(System.currentTimeMillis() + 86400000),
                        "Fecha"
                )
        );

        assertDoesNotThrow(() ->
                Validaciones.validarFecha(new Date(), "Fecha")
        );

        // Textos
        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarTexto(null, "Nombre")
        );

        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarTexto(" ", "Nombre")
        );

        // Longitudes
        assertThrows(IllegalArgumentException.class, () ->
                Validaciones.validarLongitud("123456", "Nombre", 5)
        );

        assertDoesNotThrow(() ->
                Validaciones.validarLongitud("12345", "Nombre", 5)
        );
    }

    @Test
    public void testFuncionesAuxiliares() {

        // Edad: rechaza negativos y acepta 0
        assertEquals(0, FuncionesAuxiliares.leerEdad(
                new Scanner("-1\n0\n")
        ));

        // Texto: rechaza vacío
        assertEquals("Perro", FuncionesAuxiliares.leerTexto(
                new Scanner("\nPerro\n"), "Nombre: "
        ));

        // ObjectId: rechaza uno incorrecto
        ObjectId id = new ObjectId();

        assertEquals(id, FuncionesAuxiliares.leerObjectId(
                new Scanner("incorrecto\n" + id + "\n"), "ID: "
        ));

        // Confirmación
        assertTrue(FuncionesAuxiliares.leerConfirmacion(
                new Scanner("x\ns\n"), "¿Continuar? "
        ));

        assertFalse(FuncionesAuxiliares.leerConfirmacion(
                new Scanner("n\n"), "¿Continuar? "
        ));

        // Contiene
        assertTrue(FuncionesAuxiliares.contiene("Perro", "per"));
        assertTrue(FuncionesAuxiliares.contiene("Perro", ""));
        assertFalse(FuncionesAuxiliares.contiene("Perro", "gato"));

        // Formatear fecha nula
        assertNull(FuncionesAuxiliares.formatearFecha(null));
    }

    // ------------------------------------------
    // PRUEBAS DE METADATOS
    // ------------------------------------------

    @Test
    public void testObtenerMetadatos() {

        String metadatos = Metadatos.obtenerMetadatos();

        assertNotNull(metadatos);

        // Comprobar la información general de la BBDD
        assertTrue(metadatos.contains("bd_refugio"));

        // Comprobar que aparecen las colecciones
        assertTrue(metadatos.contains("animales"));
        assertTrue(metadatos.contains("adopciones"));
        assertTrue(metadatos.contains("adoptantes"));
        assertTrue(metadatos.contains("refugio"));

        // Comprobar la información de los índices
        assertTrue(metadatos.contains("ÍNDICES:"));
        assertTrue(metadatos.contains("_id_"));
        assertTrue(metadatos.contains("B-tree ascendente"));
    }

    @Test
    public void testExportarMetadatos() throws IOException {

        Metadatos.exportarMetadatos();

        Path archivo = Paths.get("datos/metadatos/metadatos_mongodb.txt");

        // Comprobar que se ha generado el archivo
        assertTrue(Files.exists(archivo));

        // Comprobar que contiene información
        assertTrue(Files.size(archivo) > 0);

        String contenido = Files.readString(archivo);

        assertTrue(contenido.contains("bd_refugio"));
        assertTrue(contenido.contains("animales"));
        assertTrue(contenido.contains("adopciones"));
    }

    // ------------------------------------------
    // PRUEBAS DE EXPORTACIONES
    // ------------------------------------------

    @Test
    public void testExportacionesXMLYJSON() throws IOException {

        Animal animal = crearAnimal("TEST_EXPORTACION");

        animalDao.insertar(animal);

        try {

            // Exportar todos los datos a XML y JSON
            Exportaciones.exportarTodoXML();
            Exportaciones.exportarTodoJSON();

            // Comprobar que el animal aparece en algún archivo XML
            assertTrue(archivoContieneTexto(
                    "datos/xml", ".xml", "TEST_EXPORTACION"
            ));

            // Comprobar que el animal aparece en algún archivo JSON
            assertTrue(archivoContieneTexto(
                    "datos/json", ".json", "TEST_EXPORTACION"
            ));

        } finally {

            // Eliminar el animal de prueba de MongoDB
            database.getCollection("animales")
                    .deleteOne(eq("_id", animal.getId()));

            // Volver a exportar los datos sin el animal de prueba
            Exportaciones.exportarTodoXML();
            Exportaciones.exportarTodoJSON();
        }
    }

    // ------------------------------------------
    // PRUEBAS DE BÚSQUEDAS AVANZADAS
    // ------------------------------------------

    @Test
    public void testBusquedaAvanzadaAnimales() {

        AnimalService servicio = new AnimalService();

        Animal animal = crearAnimal("TEST_BUSQUEDA_ANIMAL");
        servicio.crear(animal);

        String entrada = "1\nTEST_BUSQUEDA_ANIMAL\n0\n";

        String salida = capturarSalida(() ->
                Busquedas.busquedaAvanzadaAnimales(
                        new Scanner(entrada), servicio
                )
        );

        assertTrue(salida.contains("Animales encontrados: 1"));
        assertTrue(salida.contains("TEST_BUSQUEDA_ANIMAL"));
    }

    @Test
    public void testBusquedaAvanzadaAdoptantes() {

        AdoptanteService servicio = new AdoptanteService();

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(0));
        servicio.crear(adoptante);

        String entrada = "1\n" + TEST_DNIS.get(0) + "\n0\n";

        String salida = capturarSalida(() ->
                Busquedas.busquedaAvanzadaAdoptantes(
                        new Scanner(entrada), servicio
                )
        );

        assertTrue(salida.contains("Adoptantes encontrados: 1"));
        assertTrue(salida.contains(TEST_DNIS.get(0)));
    }

    @Test
    public void testBusquedaAvanzadaAdopciones() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_BUSQUEDA_ADOPCION");
        animalService.crear(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(1));
        adoptanteService.crear(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);
        adopcionService.crear(adopcion);

        String entrada = "1\n" + animal.getId() + "\n0\n";

        String salida = capturarSalida(() ->
                Busquedas.busquedaAvanzadaAdopciones(
                        new Scanner(entrada), adopcionService, animalService
                )
        );

        assertTrue(salida.contains("Adopciones encontradas: 1"));
        assertTrue(salida.contains(TEST_DNIS.get(1)));
    }

    // ------------------------------------------
    // PRUEBAS DE ANÁLISIS Y ESTADÍSTICAS
    // ------------------------------------------

    @Test
    public void testHistoricoAdoptante() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        Animal animal = crearAnimal("TEST_HISTORICO");
        animalService.crear(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(2));
        adoptanteService.crear(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);
        adopcionService.crear(adopcion);

        String hoy = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        String entrada = TEST_DNIS.get(2) + "\n01/01/2000\n" + hoy + "\n";

        String salida = capturarSalida(() ->
                Busquedas.historicoAdoptante(
                        new Scanner(entrada),
                        adoptanteService,
                        adopcionService,
                        animalService
                )
        );

        assertTrue(salida.contains("Solicitudes encontradas: 1"));
        assertTrue(salida.contains(TEST_DNIS.get(2)));
    }

    @Test
    public void testEstadisticasRefugio() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        String hoy = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        String entrada = "01/01/2000\n" + hoy + "\n";

        // Obtener las estadísticas anteriores
        String salidaAnterior = capturarSalida(() ->
                Busquedas.estadisticasRefugio(
                        new Scanner(entrada), animalService, adopcionService
                )
        );

        int animalesAnterior = obtenerCantidad(salidaAnterior, "Animales ingresados:");
        int aprobadasAnterior = obtenerCantidad(salidaAnterior, "Adopciones aprobadas:");
        int solicitudesAnterior = obtenerCantidad(salidaAnterior,
                "Animales con solicitudes de adopción en el periodo:");
        int perrosAnterior = obtenerCantidad(salidaAnterior, "Perro:");

        // Crear los datos de prueba
        Animal animal = crearAnimal("TEST_ESTADISTICAS_REFUGIO");
        animalService.crear(animal);

        Adoptante adoptante = crearAdoptante(TEST_DNIS.get(3));
        adoptanteService.crear(adoptante);

        Adopcion adopcion = crearAdopcion(animal, adoptante);
        adopcionService.crear(adopcion);

        // Obtener las estadísticas actualizadas
        String salida = capturarSalida(() ->
                Busquedas.estadisticasRefugio(
                        new Scanner(entrada), animalService, adopcionService
                )
        );

        assertEquals(animalesAnterior + 1,
                obtenerCantidad(salida, "Animales ingresados:"));

        assertEquals(aprobadasAnterior,
                obtenerCantidad(salida, "Adopciones aprobadas:"));

        assertEquals(solicitudesAnterior + 1,
                obtenerCantidad(salida, "Animales con solicitudes de adopción en el periodo:"));

        assertEquals(perrosAnterior + 1,
                obtenerCantidad(salida, "Perro:"));
    }

    @Test
    public void testEstadisticasAdopciones() {

        AnimalService animalService = new AnimalService();
        AdoptanteService adoptanteService = new AdoptanteService();
        AdopcionService adopcionService = new AdopcionService();

        String hoy = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        String entrada = "01/01/2000\n" + hoy + "\n";

        // Obtener las estadísticas anteriores
        String salidaAnterior = capturarSalida(() ->
                Busquedas.estadisticasAdopciones(
                        new Scanner(entrada), animalService, adopcionService
                )
        );

        int resueltasAnterior = obtenerCantidad(salidaAnterior, "Solicitudes resueltas:");
        int aprobadasAnterior = obtenerCantidad(salidaAnterior, "Aprobadas:");
        int rechazadasAnterior = obtenerCantidad(salidaAnterior, "Rechazadas:");

        // Crear y aprobar una adopción
        Animal animal1 = crearAnimal("TEST_ESTADISTICAS_APROBADA");
        animalService.crear(animal1);

        Adoptante adoptante1 = crearAdoptante(TEST_DNIS.get(4));
        adoptanteService.crear(adoptante1);

        Adopcion aprobada = crearAdopcion(animal1, adoptante1);
        adopcionService.crear(aprobada);
        adopcionService.aprobar(aprobada.getId());

        // Crear y rechazar otra adopción
        Animal animal2 = crearAnimal("TEST_ESTADISTICAS_RECHAZADA");
        animalService.crear(animal2);

        Adoptante adoptante2 = crearAdoptante(TEST_DNIS.get(5));
        adoptanteService.crear(adoptante2);

        Adopcion rechazada = crearAdopcion(animal2, adoptante2);
        adopcionService.crear(rechazada);
        adopcionService.rechazar(rechazada.getId());

        // Obtener las estadísticas actualizadas
        String salida = capturarSalida(() ->
                Busquedas.estadisticasAdopciones(
                        new Scanner(entrada), animalService, adopcionService
                )
        );

        assertEquals(resueltasAnterior + 2,
                obtenerCantidad(salida, "Solicitudes resueltas:"));

        assertEquals(aprobadasAnterior + 1,
                obtenerCantidad(salida, "Aprobadas:"));

        assertEquals(rechazadasAnterior + 1,
                obtenerCantidad(salida, "Rechazadas:"));
    }

    // ------------------------------------------
    // MÉTODOS AUXILIARES
    // ------------------------------------------

    private Animal crearAnimal(String nombre) {

        Animal animal = new Animal();

        animal.setNombre(nombre);
        animal.setEspecie("Perro");
        animal.setRaza("Mestizo");
        animal.setEdad(2);
        animal.setSexo("macho");
        animal.setDescripcion("Animal de prueba");
        animal.setFechaIngreso(new Date());
        animal.setEstado("disponible");
        animal.setHistorialMedico(new ArrayList<>());
        animal.setEliminado(false);

        return animal;
    }

    private Animal crearAnimalConSexo(String nombre, String sexo) {

        Animal animal = crearAnimal(nombre);
        animal.setSexo(sexo);

        return animal;
    }

    private Adoptante crearAdoptante(String dni) {

        Adoptante adoptante = new Adoptante();

        adoptante.setDni(dni);
        adoptante.setNombre("TEST_Nombre");
        adoptante.setApellido1("TEST_Apellido");
        adoptante.setApellido2("Prueba");
        adoptante.setTelefono("612345678");
        adoptante.setDireccion("TEST_Direccion");
        adoptante.setEmail("test_" + dni.toLowerCase() + "@email.com");
        adoptante.setFechaRegistro(new Date());
        adoptante.setPreferenciasAdopcion(
                new Document("tipoAnimal", "Perro")
                        .append("tamanoPreferido", "Mediano")
        );
        adoptante.setEliminado(false);

        return adoptante;
    }

    private Adoptante crearAdoptanteConDniInvalido() {

        Adoptante adoptante = crearAdoptante("12345678Z");
        adoptante.setDni("12345678A");

        return adoptante;
    }

    private Adopcion crearAdopcion(Animal animal, Adoptante adoptante) {

        Adopcion adopcion = new Adopcion();

        adopcion.setAnimalId(animal.getId());
        adopcion.setDniAdoptante(adoptante.getDni());
        adopcion.setFechaSolicitud(new Date());
        adopcion.setEstado("pendiente");
        adopcion.setObservaciones("Solicitud de prueba");
        adopcion.setSeguimiento(new ArrayList<>());
        adopcion.setEliminado(false);

        return adopcion;
    }

    private Refugio crearRefugio() {

        Refugio refugio = new Refugio();

        refugio.setNombre("TEST_Refugio");
        refugio.setRazonSocial("TEST_Razon Social");
        refugio.setFechaApertura(new Date());
        refugio.setDireccion("TEST_Direccion");
        refugio.setCif("A58818501");
        refugio.setTelefono("612345678");
        refugio.setCorreo("test_refugio@email.com");

        return refugio;
    }

    // Comprobar si algún archivo de una carpeta contiene un texto
    private boolean archivoContieneTexto(String carpeta, String extension, String texto)
            throws IOException {

        try (Stream<Path> archivos = Files.list(Paths.get(carpeta))) {

            for (Path archivo : archivos
                    .filter(p -> p.getFileName().toString().endsWith(extension))
                    .toList()) {

                if (Files.readString(archivo).contains(texto)) {
                    return true;
                }
            }
        }

        return false;
    }

    // Capturar la salida de consola de una operación
    private String capturarSalida(Runnable operacion) {

        PrintStream salidaOriginal = System.out;
        ByteArrayOutputStream salida = new ByteArrayOutputStream();

        try (PrintStream captura = new PrintStream(salida, true, StandardCharsets.UTF_8)) {

            System.setOut(captura);
            operacion.run();

        } finally {
            System.setOut(salidaOriginal);
        }

        return salida.toString(StandardCharsets.UTF_8);
    }

    private int obtenerCantidad(String salida, String etiqueta) {

        for (String linea : salida.split("\\R")) {

            if (linea.startsWith(etiqueta)) {
                return Integer.parseInt(
                        linea.substring(etiqueta.length()).trim()
                );
            }
        }

        throw new AssertionError("No se encontró: " + etiqueta);
    }
}