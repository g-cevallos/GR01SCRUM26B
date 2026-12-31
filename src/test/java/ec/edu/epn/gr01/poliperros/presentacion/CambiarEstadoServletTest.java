package ec.edu.epn.gr01.poliperros.presentacion;

import ec.edu.epn.gr01.poliperros.datos.AnimalDAO;
import ec.edu.epn.gr01.poliperros.negocio.Animal;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CambiarEstadoServletTest {

    private Connection conexion;
    private AnimalDAO animalDAO;
    private long idLuna;
    private HttpServletRequest peticion;
    private HttpServletResponse respuesta;
    private CambiarEstadoServlet servlet;

    @BeforeEach
    void preparar() throws Exception {
        JdbcDataSource fuenteDatos = new JdbcDataSource();
        fuenteDatos.setURL("jdbc:h2:mem:poliperros_estado;MODE=MySQL");

        // Esta conexión mantiene viva la base en memoria durante la prueba.
        conexion = fuenteDatos.getConnection();
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(
                Files.readString(Path.of("db", "001_crear_animal.sql"))
            );
        }
        animalDAO = new AnimalDAO(conexion);
        idLuna = animalDAO.registrar(new Animal(
            "Luna", "Perro", null, null,
            "Hembra", "Mediano", LocalDate.of(2026, 1, 15), null
        ));

        peticion = mock(HttpServletRequest.class);
        respuesta = mock(HttpServletResponse.class);
        when(peticion.getContextPath()).thenReturn("/GR01SCRUM26B");

        servlet = new CambiarEstadoServlet(fuenteDatos);
    }

    @AfterEach
    void cerrarConexion() throws Exception {
        conexion.close();
    }

    @Test
    void debeIniciarElProcesoDeAdopcionYVolverAlListado() throws Exception {
        pedirCambio(String.valueOf(idLuna), "En proceso de adopción");

        servlet.doPost(peticion, respuesta);

        assertEquals("En proceso de adopción",
            animalDAO.buscarPorId(idLuna).orElseThrow().getEstado());
        verify(respuesta).sendRedirect("/GR01SCRUM26B/animales");
        verify(peticion).setCharacterEncoding("UTF-8");
    }

    @Test
    void debeConcretarLaAdopcionYDejarDeContarComoDisponible() throws Exception {
        animalDAO.actualizarEstado(idLuna, "En proceso de adopción");
        pedirCambio(String.valueOf(idLuna), "Adoptado");

        servlet.doPost(peticion, respuesta);

        assertEquals("Adoptado",
            animalDAO.buscarPorId(idLuna).orElseThrow().getEstado());
        assertTrue(animalDAO.listarDisponibles().isEmpty());
        verify(respuesta).sendRedirect("/GR01SCRUM26B/animales");
    }

    @Test
    void debePedirConfirmacionAlVolverDeAdoptadoADisponibleSinGuardar() throws Exception {
        animalDAO.actualizarEstado(idLuna, "Adoptado");
        pedirCambio(String.valueOf(idLuna), "Disponible");

        servlet.doPost(peticion, respuesta);

        assertEquals("Adoptado",
            animalDAO.buscarPorId(idLuna).orElseThrow().getEstado());
        verify(respuesta).sendError(HttpServletResponse.SC_CONFLICT);
        verify(respuesta, never()).sendRedirect(anyString());
    }

    @Test
    void debeVolverADisponibleSiElEncargadoConfirma() throws Exception {
        animalDAO.actualizarEstado(idLuna, "Adoptado");
        pedirCambio(String.valueOf(idLuna), "Disponible");
        when(peticion.getParameter("confirmado")).thenReturn("true");

        servlet.doPost(peticion, respuesta);

        assertEquals("Disponible",
            animalDAO.buscarPorId(idLuna).orElseThrow().getEstado());
        verify(respuesta).sendRedirect("/GR01SCRUM26B/animales");
    }

    @Test
    void debeResponder400SiElEstadoNoEsValidoSinGuardar() throws Exception {
        pedirCambio(String.valueOf(idLuna), "Perdido");

        servlet.doPost(peticion, respuesta);

        assertEquals("Disponible",
            animalDAO.buscarPorId(idLuna).orElseThrow().getEstado());
        verify(respuesta).sendError(HttpServletResponse.SC_BAD_REQUEST);
        verify(respuesta, never()).sendRedirect(anyString());
    }

    @Test
    void debeResponder404SiElAnimalNoExiste() throws Exception {
        pedirCambio("999", "Adoptado");

        servlet.doPost(peticion, respuesta);

        verify(respuesta).sendError(HttpServletResponse.SC_NOT_FOUND);
        verify(respuesta, never()).sendRedirect(anyString());
    }

    @Test
    void debeResponder404SiElIdNoEsUnNumero() throws Exception {
        pedirCambio("abc", "Adoptado");

        servlet.doPost(peticion, respuesta);

        verify(respuesta).sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Test
    void debeFallarAlIniciarSiTomcatNoTieneLaBaseDeDatos() {
        assertThrows(ServletException.class,
            () -> new CambiarEstadoServlet().init());
    }

    private void pedirCambio(String id, String estado) {
        when(peticion.getParameter("id")).thenReturn(id);
        when(peticion.getParameter("estado")).thenReturn(estado);
    }
}
