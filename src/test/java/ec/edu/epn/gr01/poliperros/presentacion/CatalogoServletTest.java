package ec.edu.epn.gr01.poliperros.presentacion;

import ec.edu.epn.gr01.poliperros.negocio.Animal;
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
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogoServletTest {

    private static final String VISTA = "/WEB-INF/views/catalogo.jsp";

    private Connection conexion;
    private HttpServletRequest peticion;
    private HttpServletResponse respuesta;
    private RequestDispatcher despachador;
    private CatalogoServlet servlet;

    @BeforeEach
    void preparar() throws Exception {
        JdbcDataSource fuenteDatos = new JdbcDataSource();
        fuenteDatos.setURL("jdbc:h2:mem:poliperros_catalogo;MODE=MySQL");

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
        when(peticion.getRequestDispatcher(VISTA)).thenReturn(despachador);

        servlet = new CatalogoServlet(fuenteDatos);
    }

    @AfterEach
    void cerrarConexion() throws Exception {
        conexion.close();
    }

    @Test
    void debeEnviarALaVistaSoloLosAnimalesDisponibles() throws Exception {
        insertar("Luna", "Disponible");
        insertar("Max", "En proceso de adopción");
        insertar("Toby", "Adoptado");

        servlet.doGet(peticion, respuesta);

        List<Animal> animales = animalesEnviados();
        assertEquals(1, animales.size());
        assertAll(
            () -> assertEquals("Luna", animales.get(0).getNombre()),
            () -> assertEquals("Perro", animales.get(0).getEspecie()),
            () -> assertEquals(3, animales.get(0).getEdad())
        );
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void debeEnviarUnaListaVaciaSiNingunoEstaDisponible() throws Exception {
        insertar("Toby", "Adoptado");

        servlet.doGet(peticion, respuesta);

        assertTrue(animalesEnviados().isEmpty());
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void debeMostrarElCatalogoSinPedirInicioDeSesion() throws Exception {
        servlet.doGet(peticion, respuesta);

        verify(peticion, never()).getSession();
        verify(peticion, never()).getSession(anyBoolean());
        verify(respuesta, never()).sendRedirect(anyString());
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void debeFallarSiNoPuedeConsultarLaBaseDeDatos() throws Exception {
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("DROP TABLE animal");
        }

        assertThrows(ServletException.class,
            () -> servlet.doGet(peticion, respuesta));
    }

    @Test
    void debeFallarAlIniciarSiTomcatNoTieneLaBaseDeDatos() {
        assertThrows(ServletException.class,
            () -> new CatalogoServlet().init());
    }

    private void insertar(String nombre, String estado) throws Exception {
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate("""
                    INSERT INTO animal
                        (nombre, especie, edad, sexo, tamanio, fecha_ingreso, estado)
                    VALUES
                        ('%s', 'Perro', 3, 'Hembra', 'Mediano', '2026-01-15', '%s')
                    """.formatted(nombre, estado));
        }
    }

    @SuppressWarnings("unchecked")
    private List<Animal> animalesEnviados() {
        ArgumentCaptor<Object> animales = ArgumentCaptor.forClass(Object.class);
        verify(peticion).setAttribute(eq("animales"), animales.capture());
        return (List<Animal>) animales.getValue();
    }
}
