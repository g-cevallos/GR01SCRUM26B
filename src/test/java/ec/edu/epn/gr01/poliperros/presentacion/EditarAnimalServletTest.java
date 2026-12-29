package ec.edu.epn.gr01.poliperros.presentacion;

import ec.edu.epn.gr01.poliperros.datos.AnimalDAO;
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
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EditarAnimalServletTest {

    private static final String VISTA = "/WEB-INF/views/editarAnimal.jsp";
    private static final LocalDate FECHA_INGRESO = LocalDate.of(2026, 1, 15);

    private Connection conexion;
    private AnimalDAO animalDAO;
    private long idLuna;
    private HttpServletRequest peticion;
    private HttpServletResponse respuesta;
    private RequestDispatcher despachador;
    private EditarAnimalServlet servlet;

    @BeforeEach
    void preparar() throws Exception {
        JdbcDataSource fuenteDatos = new JdbcDataSource();
        fuenteDatos.setURL("jdbc:h2:mem:poliperros_editar;MODE=MySQL");

        // Esta conexión mantiene viva la base en memoria durante la prueba.
        conexion = fuenteDatos.getConnection();
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(
                Files.readString(Path.of("db", "001_crear_animal.sql"))
            );
        }
        animalDAO = new AnimalDAO(conexion);
        idLuna = animalDAO.registrar(new Animal(
            "Luna", "Perro", "Mestizo", 3,
            "Hembra", "Mediano", FECHA_INGRESO, "Rescate"
        ));

        peticion = mock(HttpServletRequest.class);
        respuesta = mock(HttpServletResponse.class);
        despachador = mock(RequestDispatcher.class);
        when(peticion.getContextPath()).thenReturn("/GR01SCRUM26B");
        when(peticion.getRequestDispatcher(VISTA)).thenReturn(despachador);

        servlet = new EditarAnimalServlet(fuenteDatos);
    }

    @AfterEach
    void cerrarConexion() throws Exception {
        conexion.close();
    }

    @Test
    void debeMostrarElFormularioConLosDatosActuales() throws Exception {
        when(peticion.getParameter("id")).thenReturn(String.valueOf(idLuna));

        servlet.doGet(peticion, respuesta);

        Animal mostrado = (Animal) atributoMostrado("animal");
        assertEquals(idLuna, mostrado.getId());
        assertEquals("Luna", mostrado.getNombre());
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void debeGuardarLosCambiosYVolverAlListado() throws Exception {
        completarFormulario(
            idLuna, "Lunita", "Gato", "Siamés", "4",
            "Macho", "Pequeño", "2026-01-10", "Donación"
        );

        servlet.doPost(peticion, respuesta);

        Animal guardado = animalDAO.buscarPorId(idLuna).orElseThrow();
        assertAll(
            () -> assertEquals("Lunita", guardado.getNombre()),
            () -> assertEquals("Gato", guardado.getEspecie()),
            () -> assertEquals("Siamés", guardado.getRaza()),
            () -> assertEquals(4, guardado.getEdad()),
            () -> assertEquals("Macho", guardado.getSexo()),
            () -> assertEquals("Pequeño", guardado.getTamanio()),
            () -> assertEquals(LocalDate.of(2026, 1, 10), guardado.getFechaIngreso()),
            () -> assertEquals("Donación", guardado.getOrigenIngreso())
        );
        verify(respuesta).sendRedirect("/GR01SCRUM26B/animales");
        verify(peticion).setCharacterEncoding("UTF-8");
    }

    @Test
    void debeIndicarElDatoObligatorioQueFaltaSinGuardar() throws Exception {
        completarFormulario(
            idLuna, "", "Gato", "", "",
            "Hembra", "Mediano", "2026-01-15", ""
        );

        servlet.doPost(peticion, respuesta);

        assertEquals(
            Map.of("nombre", "El nombre es obligatorio."),
            atributoMostrado("errores")
        );
        verificarQueNoSeGuardo();
    }

    @Test
    void debePedirCorregirUnaFechaFuturaSinGuardar() throws Exception {
        completarFormulario(
            idLuna, "Lunita", "Perro", "", "", "Hembra", "Mediano",
            LocalDate.now().plusDays(1).toString(), ""
        );

        servlet.doPost(peticion, respuesta);

        assertEquals(
            Map.of("fechaIngreso",
                "La fecha de ingreso no puede ser posterior a hoy. Corríjala."),
            atributoMostrado("errores")
        );
        verificarQueNoSeGuardo();
    }

    @Test
    void debeAvisarEdadYFechaMalEscritasSinGuardar() throws Exception {
        completarFormulario(
            idLuna, "Lunita", "Perro", "", "tres",
            "Hembra", "Mediano", "31/12/2025", ""
        );

        servlet.doPost(peticion, respuesta);

        assertEquals(
            Map.of(
                "edad", "La edad debe ser un número entero.",
                "fechaIngreso", "La fecha de ingreso no es válida."
            ),
            atributoMostrado("errores")
        );
        verificarQueNoSeGuardo();
    }

    @Test
    void debeResponder404AlAbrirUnAnimalQueNoExiste() throws Exception {
        when(peticion.getParameter("id")).thenReturn("999");

        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendError(HttpServletResponse.SC_NOT_FOUND);
        verify(despachador, never()).forward(peticion, respuesta);
    }

    @Test
    void debeResponder404AlGuardarUnAnimalQueNoExiste() throws Exception {
        completarFormulario(
            999, "Lunita", "Perro", "", "",
            "Hembra", "Mediano", "2026-01-15", ""
        );

        servlet.doPost(peticion, respuesta);

        verify(respuesta).sendError(HttpServletResponse.SC_NOT_FOUND);
        verify(respuesta, never()).sendRedirect(anyString());
    }

    @Test
    void debeResponder404SiElIdNoEsUnNumero() throws Exception {
        when(peticion.getParameter("id")).thenReturn("abc");

        servlet.doGet(peticion, respuesta);
        servlet.doPost(peticion, respuesta);

        verify(respuesta, times(2)).sendError(HttpServletResponse.SC_NOT_FOUND);
        verify(despachador, never()).forward(peticion, respuesta);
    }

    @Test
    void debeFallarAlIniciarSiTomcatNoTieneLaBaseDeDatos() {
        assertThrows(ServletException.class,
            () -> new EditarAnimalServlet().init());
    }

    private void completarFormulario(
        long id, String nombre, String especie, String raza, String edad,
        String sexo, String tamanio, String fechaIngreso, String origen) {

        when(peticion.getParameter("id")).thenReturn(String.valueOf(id));
        when(peticion.getParameter("nombre")).thenReturn(nombre);
        when(peticion.getParameter("especie")).thenReturn(especie);
        when(peticion.getParameter("raza")).thenReturn(raza);
        when(peticion.getParameter("edad")).thenReturn(edad);
        when(peticion.getParameter("sexo")).thenReturn(sexo);
        when(peticion.getParameter("tamanio")).thenReturn(tamanio);
        when(peticion.getParameter("fechaIngreso")).thenReturn(fechaIngreso);
        when(peticion.getParameter("origenIngreso")).thenReturn(origen);
    }

    private Object atributoMostrado(String nombre) {
        ArgumentCaptor<Object> valor = ArgumentCaptor.forClass(Object.class);
        verify(peticion).setAttribute(eq(nombre), valor.capture());
        return valor.getValue();
    }

    private void verificarQueNoSeGuardo() throws Exception {
        Animal luna = animalDAO.buscarPorId(idLuna).orElseThrow();
        assertAll(
            () -> assertEquals("Luna", luna.getNombre()),
            () -> assertEquals("Perro", luna.getEspecie()),
            () -> assertEquals(FECHA_INGRESO, luna.getFechaIngreso())
        );
        verify(despachador).forward(peticion, respuesta);
        verify(respuesta, never()).sendRedirect(anyString());
    }
}
