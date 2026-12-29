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

class ListarAnimalesServletTest {

    private static final String VISTA = "/WEB-INF/views/listarAnimales.jsp";

    private Connection conexion;
    private HttpServletRequest peticion;
    private HttpServletResponse respuesta;
    private RequestDispatcher despachador;
    private ListarAnimalesServlet servlet;

    @BeforeEach
    void preparar() throws Exception {
        JdbcDataSource fuenteDatos = new JdbcDataSource();
        fuenteDatos.setURL("jdbc:h2:mem:poliperros_listado;MODE=MySQL");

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

        servlet = new ListarAnimalesServlet(fuenteDatos);
    }

    @AfterEach
    void cerrarConexion() throws Exception {
        conexion.close();
    }

    @Test
    void debeEnviarLosAnimalesRegistradosALaVista() throws Exception {
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate("""
                    INSERT INTO animal
                        (nombre, especie, sexo, tamanio, fecha_ingreso)
                    VALUES
                        ('Luna', 'Perro', 'Hembra', 'Mediano', '2026-01-15')
                    """);
        }

        servlet.doGet(peticion, respuesta);

        List<Animal> animales = animalesEnviados();
        assertEquals(1, animales.size());
        assertEquals("Luna", animales.get(0).getNombre());
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void debeEnviarUnaListaVaciaSiNoHayAnimales() throws Exception {
        servlet.doGet(peticion, respuesta);

        assertTrue(animalesEnviados().isEmpty());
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
            () -> new ListarAnimalesServlet().init());
    }

    @SuppressWarnings("unchecked")
    private List<Animal> animalesEnviados() {
        ArgumentCaptor<Object> animales = ArgumentCaptor.forClass(Object.class);
        verify(peticion).setAttribute(eq("animales"), animales.capture());
        return (List<Animal>) animales.getValue();
    }
}
