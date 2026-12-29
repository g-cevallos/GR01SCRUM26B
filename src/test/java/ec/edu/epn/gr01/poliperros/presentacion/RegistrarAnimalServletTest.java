package ec.edu.epn.gr01.poliperros.presentacion;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegistrarAnimalServletTest {

    private static final String VISTA = "/WEB-INF/views/registrarAnimal.jsp";

    private Connection conexion;
    private HttpServletRequest peticion;
    private HttpServletResponse respuesta;
    private RequestDispatcher despachador;
    private RegistrarAnimalServlet servlet;

    @BeforeEach
    void preparar() throws Exception {
        JdbcDataSource fuenteDatos = new JdbcDataSource();
        fuenteDatos.setURL("jdbc:h2:mem:poliperros_servlet;MODE=MySQL");

        // Esta conexión mantiene viva la base en memoria durante la prueba.
        conexion = fuenteDatos.getConnection();
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(
                Files.readString(Path.of("db", "001_crear_animal.sql"))
            );
        }

        peticion = mock(HttpServletRequest.class);
        respuesta = mock(HttpServletResponse.class);
        despachador = mock(RequestDispatcher.class);
        when(peticion.getContextPath()).thenReturn("/GR01SCRUM26B");
        when(peticion.getRequestDispatcher(VISTA)).thenReturn(despachador);

        servlet = new RegistrarAnimalServlet(fuenteDatos);
    }

    @AfterEach
    void cerrarConexion() throws Exception {
        conexion.close();
    }

    @Test
    void debeMostrarElFormularioDeRegistro() throws Exception {
        servlet.doGet(peticion, respuesta);

        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void debeRegistrarAnimalConTodosSusDatos() throws Exception {
        completarFormulario(
            "Luna", "Perro", "Mestizo", "3",
            "Hembra", "Mediano", "2026-01-15", "Rescate"
        );

        servlet.doPost(peticion, respuesta);

        try (Statement sentencia = conexion.createStatement();
             ResultSet animal = sentencia.executeQuery("SELECT * FROM animal")) {

            assertTrue(animal.next());
            long id = animal.getLong("id");

            assertAll(
                () -> assertTrue(id > 0),
                () -> assertEquals("Luna", animal.getString("nombre")),
                () -> assertEquals("Perro", animal.getString("especie")),
                () -> assertEquals("Mestizo", animal.getString("raza")),
                () -> assertEquals(3, animal.getInt("edad")),
                () -> assertEquals("Hembra", animal.getString("sexo")),
                () -> assertEquals("Mediano", animal.getString("tamanio")),
                () -> assertEquals(LocalDate.of(2026, 1, 15),
                    animal.getDate("fecha_ingreso").toLocalDate()),
                () -> assertEquals("Rescate", animal.getString("origen_ingreso")),
                () -> assertEquals("Disponible", animal.getString("estado"))
            );
            verify(respuesta).sendRedirect(
                "/GR01SCRUM26B/animales/registrar?id=" + id);
            verify(peticion).setCharacterEncoding("UTF-8");
        }
    }

    @Test
    void debeRegistrarSoloConLosDatosObligatorios() throws Exception {
        // El navegador envía vacíos los campos que no se completan.
        completarFormulario(
            "Max", "Perro", "", "",
            "Macho", "Grande", "2026-01-15", "   "
        );

        servlet.doPost(peticion, respuesta);

        try (Statement sentencia = conexion.createStatement();
             ResultSet animal = sentencia.executeQuery("SELECT * FROM animal")) {

            assertTrue(animal.next());
            assertAll(
                () -> assertNull(animal.getString("raza")),
                () -> assertNull(animal.getObject("edad")),
                () -> assertNull(animal.getString("origen_ingreso")),
                () -> assertEquals("Disponible", animal.getString("estado"))
            );
        }
    }

    @Test
    void debeIndicarLosDatosObligatoriosQueFaltanSinRegistrar() throws Exception {
        completarFormulario("", "", "", "", "", "", "", "");

        servlet.doPost(peticion, respuesta);

        assertEquals(
            Set.of("nombre", "especie", "sexo", "tamanio", "fechaIngreso"),
            erroresMostrados().keySet()
        );
        verificarQueNoSeRegistro();
    }

    @Test
    void debePedirCorregirUnaFechaFuturaSinRegistrar() throws Exception {
        completarFormulario(
            "Luna", "Perro", "", "", "Hembra", "Mediano",
            LocalDate.now().plusDays(1).toString(), ""
        );

        servlet.doPost(peticion, respuesta);

        assertEquals(
            "La fecha de ingreso no puede ser posterior a hoy. Corríjala.",
            erroresMostrados().get("fechaIngreso")
        );
        verificarQueNoSeRegistro();
    }

    @Test
    void debeAvisarEdadYFechaMalEscritasSinRegistrar() throws Exception {
        completarFormulario(
            "Luna", "Perro", "", "tres", "Hembra", "Mediano", "31/12/2025", ""
        );

        servlet.doPost(peticion, respuesta);

        assertEquals(
            Map.of(
                "edad", "La edad debe ser un número entero.",
                "fechaIngreso", "La fecha de ingreso no es válida."
            ),
            erroresMostrados()
        );
        verificarQueNoSeRegistro();
    }

    @Test
    void debeFallarAlIniciarSiTomcatNoTieneLaBaseDeDatos() {
        assertThrows(ServletException.class,
            () -> new RegistrarAnimalServlet().init());
    }

    private void completarFormulario(
        String nombre, String especie, String raza, String edad,
        String sexo, String tamanio, String fechaIngreso, String origen) {

        when(peticion.getParameter("nombre")).thenReturn(nombre);
        when(peticion.getParameter("especie")).thenReturn(especie);
        when(peticion.getParameter("raza")).thenReturn(raza);
        when(peticion.getParameter("edad")).thenReturn(edad);
        when(peticion.getParameter("sexo")).thenReturn(sexo);
        when(peticion.getParameter("tamanio")).thenReturn(tamanio);
        when(peticion.getParameter("fechaIngreso")).thenReturn(fechaIngreso);
        when(peticion.getParameter("origenIngreso")).thenReturn(origen);
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> erroresMostrados() {
        ArgumentCaptor<Object> errores = ArgumentCaptor.forClass(Object.class);
        verify(peticion).setAttribute(eq("errores"), errores.capture());
        return (Map<String, String>) errores.getValue();
    }

    private void verificarQueNoSeRegistro() throws Exception {
        try (Statement sentencia = conexion.createStatement();
             ResultSet total = sentencia.executeQuery("SELECT COUNT(*) FROM animal")) {

            assertTrue(total.next());
            assertEquals(0, total.getInt(1));
        }
        verify(despachador).forward(peticion, respuesta);
        verify(respuesta, never()).sendRedirect(anyString());
    }
}
