package ec.edu.epn.gr01.poliperros.presentacion;

import ec.edu.epn.gr01.poliperros.datos.AnimalDAO;
import ec.edu.epn.gr01.poliperros.negocio.Animal;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DetalleAnimalServletTest {

    private static final String VISTA = "/WEB-INF/views/detalleAnimal.jsp";
    private static final LocalDate FECHA_INGRESO = LocalDate.of(2026, 12, 15);

    private Connection conexion;
    private AnimalDAO animalDAO;
    private HttpServletRequest peticion;
    private HttpServletResponse respuesta;
    private RequestDispatcher detalle;
    private DetalleAnimalServlet servlet;

    @BeforeEach
    void preparar() throws Exception {
        JdbcDataSource fuenteDatos = new JdbcDataSource();
        fuenteDatos.setURL("jdbc:h2:mem:poliperros_detalle;MODE=MySQL");
        conexion = fuenteDatos.getConnection();
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(Files.readString(Path.of("db", "001_crear_animal.sql")));
        }
        animalDAO = new AnimalDAO(conexion);

        peticion = mock(HttpServletRequest.class);
        respuesta = mock(HttpServletResponse.class);
        detalle = mock(RequestDispatcher.class);
        when(peticion.getRequestDispatcher(VISTA)).thenReturn(detalle);
        servlet = new DetalleAnimalServlet(fuenteDatos);
    }

    @AfterEach
    void cerrarConexion() throws Exception {
        conexion.close();
    }

    @Test
    void debeExponerLaRutaPublicaDelDetalle() {
        WebServlet ruta = DetalleAnimalServlet.class.getAnnotation(WebServlet.class);

        assertArrayEquals(new String[]{"/catalogo/detalle"},
            ruta == null ? new String[0] : ruta.value());
    }

    @Test
    void debeEnviarLosDatosRegistradosDelAnimalSeleccionado() throws Exception {
        animalDAO.registrar(new Animal(
            "Max", "Gato", null, null, "Macho", "Pequeño", FECHA_INGRESO, null
        ));
        long id = animalDAO.registrar(new Animal(
            "Luna", "Perro", "Mestiza", 3, "Hembra", "Mediano", FECHA_INGRESO, "Rescate"
        ));
        when(peticion.getParameter("id")).thenReturn(Long.toString(id));

        servlet.doGet(peticion, respuesta);

        Animal animal = animalEnviado();
        assertAll(
            () -> assertEquals(id, animal.getId()),
            () -> assertEquals("Luna", animal.getNombre()),
            () -> assertEquals("Perro", animal.getEspecie()),
            () -> assertEquals("Mestiza", animal.getRaza()),
            () -> assertEquals(3, animal.getEdad()),
            () -> assertEquals("Hembra", animal.getSexo()),
            () -> assertEquals("Mediano", animal.getTamanio()),
            () -> assertEquals(FECHA_INGRESO, animal.getFechaIngreso()),
            () -> assertEquals("Rescate", animal.getOrigenIngreso()),
            () -> assertEquals("Disponible", animal.getEstado())
        );
        verify(detalle).forward(peticion, respuesta);
        verify(peticion, never()).getSession();
        verify(peticion, never()).getSession(org.mockito.ArgumentMatchers.anyBoolean());
    }

    @Test
    void debeConservarAusentesLosDatosOpcionalesNoRegistrados() throws Exception {
        long id = animalDAO.registrar(new Animal(
            "Luna", "Perro", null, null, "Hembra", "Mediano", FECHA_INGRESO, null
        ));
        when(peticion.getParameter("id")).thenReturn(Long.toString(id));

        servlet.doGet(peticion, respuesta);

        Animal animal = animalEnviado();
        assertAll(
            () -> assertNull(animal.getRaza()),
            () -> assertNull(animal.getEdad()),
            () -> assertNull(animal.getOrigenIngreso())
        );
        verify(detalle).forward(peticion, respuesta);
    }

    @Test
    void debeConservarLaEdadCero() throws Exception {
        long id = animalDAO.registrar(new Animal(
            "Luna", "Perro", null, 0, "Hembra", "Mediano", FECHA_INGRESO, null
        ));
        when(peticion.getParameter("id")).thenReturn(Long.toString(id));

        servlet.doGet(peticion, respuesta);

        assertEquals(0, animalEnviado().getEdad());
        verify(detalle).forward(peticion, respuesta);
    }

    @Test
    void debeResponder404SiFaltaElId() throws Exception {
        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendError(HttpServletResponse.SC_NOT_FOUND);
        verify(peticion, never()).getRequestDispatcher(anyString());
    }

    @Test
    void debeResponder404SiElIdNoEsUnNumero() throws Exception {
        when(peticion.getParameter("id")).thenReturn("Luna");

        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendError(HttpServletResponse.SC_NOT_FOUND);
        verify(peticion, never()).getRequestDispatcher(anyString());
    }

    @Test
    void debeResponder404SiElAnimalNoExiste() throws Exception {
        when(peticion.getParameter("id")).thenReturn("999");

        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendError(HttpServletResponse.SC_NOT_FOUND);
        verify(peticion, never()).getRequestDispatcher(anyString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"En proceso de adopción", "Adoptado"})
    void debeVolverAlCatalogoConAvisoSiElAnimalDejoDeEstarDisponible(String estado)
        throws Exception {

        long id = animalDAO.registrar(new Animal(
            "Luna", "Perro", null, null, "Hembra", "Mediano", FECHA_INGRESO, null
        ));
        animalDAO.actualizarEstado(id, estado);
        when(peticion.getParameter("id")).thenReturn(Long.toString(id));
        when(peticion.getContextPath()).thenReturn("/GR01SCRUM26B");

        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendRedirect("/GR01SCRUM26B/catalogo?aviso=animal-no-disponible");
        verify(peticion, never()).setAttribute(eq("animal"), any());
        verify(peticion, never()).getRequestDispatcher(anyString());
    }

    private Animal animalEnviado() {
        ArgumentCaptor<Animal> animal = ArgumentCaptor.forClass(Animal.class);
        verify(peticion).setAttribute(eq("animal"), animal.capture());
        return animal.getValue();
    }
}
