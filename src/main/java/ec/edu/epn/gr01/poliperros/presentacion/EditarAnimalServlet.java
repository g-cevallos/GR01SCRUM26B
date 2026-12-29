package ec.edu.epn.gr01.poliperros.presentacion;

import ec.edu.epn.gr01.poliperros.datos.AnimalDAO;
import ec.edu.epn.gr01.poliperros.negocio.Animal;
import ec.edu.epn.gr01.poliperros.negocio.ValidadorAnimal;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

@WebServlet("/animales/editar")
public class EditarAnimalServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/editarAnimal.jsp";
    private static final String RECURSO_BD = "java:comp/env/jdbc/poliperros";

    private final ValidadorAnimal validador = new ValidadorAnimal();
    private DataSource fuenteDatos;

    /** Lo usa Tomcat; la base de datos se obtiene en init. */
    public EditarAnimalServlet() {
    }

    EditarAnimalServlet(DataSource fuenteDatos) {
        this.fuenteDatos = fuenteDatos;
    }

    @Override
    public void init() throws ServletException {
        try {
            fuenteDatos = (DataSource) new InitialContext().lookup(RECURSO_BD);
        } catch (NamingException e) {
            throw new ServletException("No se encontró el recurso " + RECURSO_BD, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

        OptionalLong id = leerId(req);
        Optional<Animal> animal = id.isPresent()
            ? buscar(id.getAsLong())
            : Optional.empty();

        if (animal.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        req.setAttribute("animal", animal.get());
        mostrarFormulario(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        OptionalLong id = leerId(req);
        if (id.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Map<String, String> erroresDeFormato = new LinkedHashMap<>();
        Animal animal = leerAnimal(req, id.getAsLong(), erroresDeFormato);

        Map<String, String> errores = validador.validar(animal);
        // Un dato mal escrito no debe informarse como faltante.
        errores.putAll(erroresDeFormato);

        if (!errores.isEmpty()) {
            req.setAttribute("errores", errores);
            mostrarFormulario(req, resp);
            return;
        }

        if (!actualizar(animal)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/animales");
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

        req.getRequestDispatcher(VISTA).forward(req, resp);
    }

    private Optional<Animal> buscar(long id) throws ServletException {
        try (Connection conexion = fuenteDatos.getConnection()) {
            return new AnimalDAO(conexion).buscarPorId(id);
        } catch (SQLException e) {
            throw new ServletException("No se pudo buscar el animal.", e);
        }
    }

    private boolean actualizar(Animal animal) throws ServletException {
        try (Connection conexion = fuenteDatos.getConnection()) {
            return new AnimalDAO(conexion).actualizar(animal);
        } catch (SQLException e) {
            throw new ServletException("No se pudo actualizar el animal.", e);
        }
    }

    /** Vacío si el ID falta o no es un número. */
    private OptionalLong leerId(HttpServletRequest req) {
        try {
            return OptionalLong.of(Long.parseLong(req.getParameter("id")));
        } catch (NumberFormatException e) {
            return OptionalLong.empty();
        }
    }

    private Animal leerAnimal(HttpServletRequest req, long id,
                              Map<String, String> errores) {
        return new Animal(
            id,
            leerTexto(req, "nombre"),
            leerTexto(req, "especie"),
            leerTexto(req, "raza"),
            leerEdad(req, errores),
            leerTexto(req, "sexo"),
            leerTexto(req, "tamanio"),
            leerFechaIngreso(req, errores),
            leerTexto(req, "origenIngreso"),
            null // El estado no se edita aquí y actualizar no lo guarda.
        );
    }

    private Integer leerEdad(HttpServletRequest req, Map<String, String> errores) {
        String edad = leerTexto(req, "edad");
        try {
            return edad == null ? null : Integer.valueOf(edad);
        } catch (NumberFormatException e) {
            errores.put("edad", "La edad debe ser un número entero.");
            return null;
        }
    }

    private LocalDate leerFechaIngreso(HttpServletRequest req, Map<String, String> errores) {
        String fecha = leerTexto(req, "fechaIngreso");
        try {
            return fecha == null ? null : LocalDate.parse(fecha);
        } catch (DateTimeParseException e) {
            errores.put("fechaIngreso", "La fecha de ingreso no es válida.");
            return null;
        }
    }

    /** Un campo vacío o ausente es un dato sin completar: null. */
    private String leerTexto(HttpServletRequest req, String campo) {
        String valor = req.getParameter(campo);
        return valor == null || valor.isBlank() ? null : valor;
    }
}
