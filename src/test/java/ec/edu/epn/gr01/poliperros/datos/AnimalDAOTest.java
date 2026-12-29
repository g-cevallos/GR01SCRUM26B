package ec.edu.epn.gr01.poliperros.datos;

import ec.edu.epn.gr01.poliperros.negocio.Animal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AnimalDAOTest {

    private static final LocalDate FECHA_INGRESO =
        LocalDate.of(2026, 12, 28);

    private Connection conexion;
    private AnimalDAO animalDAO;

    @BeforeEach
    void prepararBaseDatos() throws Exception {

        conexion = DriverManager.getConnection(
            "jdbc:h2:mem:poliperros_dao;MODE=MySQL", "sa", ""
        );

        String script = Files.readString(
            Path.of("db", "001_crear_animal.sql")
        );

        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(script);
        }

        animalDAO = new AnimalDAO(conexion);
    }

    @AfterEach
    void cerrarConexion() throws Exception {
        if (conexion != null) {
            conexion.close();
        }
    }

    @Test
    void debeListarLosAnimalesRegistradosPorId() throws Exception {

        long primero = animalDAO.registrar(new Animal(
            "Luna", "Perro", "Mestizo", 3,
            "Hembra", "Mediano", FECHA_INGRESO, "Rescate"
        ));
        long segundo = animalDAO.registrar(new Animal(
            "Max", "Gato", null, null,
            "Macho", "Grande", FECHA_INGRESO, null
        ));

        var animales = animalDAO.listar();

        assertEquals(2, animales.size());
        Animal luna = animales.get(0);
        Animal max = animales.get(1);
        assertAll(
            () -> assertEquals(primero, luna.getId()),
            () -> assertEquals("Luna", luna.getNombre()),
            () -> assertEquals("Perro", luna.getEspecie()),
            () -> assertEquals("Mestizo", luna.getRaza()),
            () -> assertEquals(3, luna.getEdad()),
            () -> assertEquals("Hembra", luna.getSexo()),
            () -> assertEquals("Mediano", luna.getTamanio()),
            () -> assertEquals(FECHA_INGRESO, luna.getFechaIngreso()),
            () -> assertEquals("Rescate", luna.getOrigenIngreso()),
            () -> assertEquals("Disponible", luna.getEstado()),
            () -> assertEquals(segundo, max.getId()),
            () -> assertNull(max.getRaza()),
            () -> assertNull(max.getEdad()),
            () -> assertNull(max.getOrigenIngreso())
        );
    }

    @Test
    void debeListarVacioSiNoHayAnimales() throws Exception {
        assertTrue(animalDAO.listar().isEmpty());
    }

    @Test
    void debeBuscarUnAnimalPorSuId() throws Exception {

        animalDAO.registrar(new Animal(
            "Luna", "Perro", "Mestizo", 3,
            "Hembra", "Mediano", FECHA_INGRESO, "Rescate"
        ));
        long idMax = animalDAO.registrar(new Animal(
            "Max", "Gato", null, null,
            "Macho", "Grande", FECHA_INGRESO, null
        ));

        Animal encontrado = animalDAO.buscarPorId(idMax).orElseThrow();

        assertAll(
            () -> assertEquals(idMax, encontrado.getId()),
            () -> assertEquals("Max", encontrado.getNombre()),
            () -> assertEquals("Gato", encontrado.getEspecie()),
            () -> assertEquals("Disponible", encontrado.getEstado())
        );
    }

    @Test
    void debeDevolverVacioSiElAnimalBuscadoNoExiste() throws Exception {
        assertTrue(animalDAO.buscarPorId(999).isEmpty());
    }

    @Test
    void debeActualizarSoloLosDatosDelAnimalIndicado() throws Exception {
        long idLuna = registrarAnimal("Luna");
        long idMax = registrarAnimal("Max");
        LocalDate nuevaFecha = FECHA_INGRESO.minusDays(1);

        animalDAO.actualizar(new Animal(
            idLuna, "Lunita", "Gato", "Siamés", 4,
            "Macho", "Pequeño", nuevaFecha, "Donación", "Disponible"
        ));

        Animal luna = animalDAO.buscarPorId(idLuna).orElseThrow();
        Animal max = animalDAO.buscarPorId(idMax).orElseThrow();
        assertAll(
            () -> assertEquals("Lunita", luna.getNombre()),
            () -> assertEquals("Gato", luna.getEspecie()),
            () -> assertEquals("Siamés", luna.getRaza()),
            () -> assertEquals(4, luna.getEdad()),
            () -> assertEquals("Macho", luna.getSexo()),
            () -> assertEquals("Pequeño", luna.getTamanio()),
            () -> assertEquals(nuevaFecha, luna.getFechaIngreso()),
            () -> assertEquals("Donación", luna.getOrigenIngreso()),
            () -> assertEquals("Max", max.getNombre()),
            () -> assertEquals("Perro", max.getEspecie())
        );
    }

    @Test
    void debePermitirQuitarLosDatosOpcionalesAlActualizar() throws Exception {
        long id = animalDAO.registrar(new Animal(
            "Luna", "Perro", "Mestizo", 3,
            "Hembra", "Mediano", FECHA_INGRESO, "Rescate"
        ));

        animalDAO.actualizar(animalSinOpcionales(id, "Luna"));

        Animal luna = animalDAO.buscarPorId(id).orElseThrow();
        assertAll(
            () -> assertNull(luna.getRaza()),
            () -> assertNull(luna.getEdad()),
            () -> assertNull(luna.getOrigenIngreso())
        );
    }

    @Test
    void debeConservarElEstadoAlActualizarLosDatos() throws Exception {
        long id = registrarAnimal("Luna");
        animalDAO.actualizarEstado(id, "Adoptado");

        animalDAO.actualizar(animalSinOpcionales(id, "Lunita"));

        Animal luna = animalDAO.buscarPorId(id).orElseThrow();
        assertEquals("Lunita", luna.getNombre());
        assertEquals("Adoptado", luna.getEstado());
    }

    @Test
    void debeIndicarSiExisteElAnimalQueSeActualiza() throws Exception {
        long id = registrarAnimal("Luna");

        assertTrue(animalDAO.actualizar(animalSinOpcionales(id, "Lunita")));
        assertFalse(animalDAO.actualizar(animalSinOpcionales(id + 1, "Max")));
    }

    @Test
    void debeRegistrarAnimalConTodosSusDatos() throws Exception {

        Animal animal = new Animal(
            "Luna", "Perro", "Mestizo", 3,
            "Hembra", "Mediano", FECHA_INGRESO, "Rescate"
        );

        long id = animalDAO.registrar(animal);

        assertTrue(id > 0);

        try (PreparedStatement sentencia = conexion.prepareStatement(
            "SELECT * FROM animal WHERE id = ?")) {

            sentencia.setLong(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {

                assertTrue(resultado.next());

                assertAll(
                    () -> assertEquals("Luna", resultado.getString("nombre")),
                    () -> assertEquals("Perro", resultado.getString("especie")),
                    () -> assertEquals("Mestizo", resultado.getString("raza")),
                    () -> assertEquals(3, resultado.getInt("edad")),
                    () -> assertEquals("Hembra", resultado.getString("sexo")),
                    () -> assertEquals("Mediano", resultado.getString("tamanio")),
                    () -> assertEquals(FECHA_INGRESO,
                        resultado.getDate("fecha_ingreso").toLocalDate()),
                    () -> assertEquals("Rescate", resultado.getString("origen_ingreso")),
                    () -> assertEquals("Disponible", resultado.getString("estado"))
                );
            }
        }
    }

    @Test
    void debeRegistrarAnimalSinDatosOpcionales() throws Exception {

        Animal animal = new Animal(
            "Max", "Perro", null, null,
            "Macho", "Grande", FECHA_INGRESO, null
        );

        long id = animalDAO.registrar(animal);

        assertTrue(id > 0);

        try (PreparedStatement sentencia = conexion.prepareStatement(
            "SELECT raza, edad, origen_ingreso FROM animal WHERE id = ?")) {

            sentencia.setLong(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {

                assertTrue(resultado.next());

                assertAll(
                    () -> assertNull(resultado.getString("raza")),
                    () -> assertNull(resultado.getObject("edad")),
                    () -> assertNull(resultado.getString("origen_ingreso"))
                );
            }
        }
    }

    @Test
    void debeGuardarElNuevoEstadoDelAnimal() throws Exception {
        long id = registrarAnimal("Luna");

        animalDAO.actualizarEstado(id, "En proceso de adopción");
        assertEquals("En proceso de adopción",
            animalDAO.listar().get(0).getEstado());

        animalDAO.actualizarEstado(id, "Adoptado");
        assertEquals("Adoptado", animalDAO.listar().get(0).getEstado());
    }

    @Test
    void debeCambiarSoloElEstadoDelAnimalIndicado() throws Exception {
        long idLuna = registrarAnimal("Luna");
        registrarAnimal("Max");

        animalDAO.actualizarEstado(idLuna, "Adoptado");

        assertEquals("Adoptado", animalDAO.listar().get(0).getEstado());
        assertEquals("Disponible", animalDAO.listar().get(1).getEstado());
    }

    @Test
    void debeIndicarSiElAnimalExiste() throws Exception {
        long id = registrarAnimal("Luna");

        assertTrue(animalDAO.actualizarEstado(id, "Adoptado"));
        assertFalse(animalDAO.actualizarEstado(id + 1, "Adoptado"));
    }

    @Test
    void debeListarSoloLosAnimalesDisponibles() throws Exception {
        long idLuna = registrarAnimal("Luna");
        long idMax = registrarAnimal("Max");
        long idToby = registrarAnimal("Toby");
        animalDAO.actualizarEstado(idMax, "En proceso de adopción");
        animalDAO.actualizarEstado(idToby, "Adoptado");

        var disponibles = animalDAO.listarDisponibles();

        assertEquals(1, disponibles.size());
        assertEquals(idLuna, disponibles.get(0).getId());
        assertEquals("Disponible", disponibles.get(0).getEstado());
    }

    @Test
    void debeListarVacioSiNingunAnimalEstaDisponible() throws Exception {
        animalDAO.actualizarEstado(registrarAnimal("Luna"), "Adoptado");

        assertTrue(animalDAO.listarDisponibles().isEmpty());
    }

    /** Animal en estado Disponible, solo con los datos obligatorios. */
    private Animal animalSinOpcionales(long id, String nombre) {
        return new Animal(
            id, nombre, "Perro", null, null,
            "Hembra", "Mediano", FECHA_INGRESO, null, "Disponible"
        );
    }

    private long registrarAnimal(String nombre) throws Exception {
        return animalDAO.registrar(new Animal(
            nombre, "Perro", null, null,
            "Hembra", "Mediano", FECHA_INGRESO, null
        ));
    }
}
