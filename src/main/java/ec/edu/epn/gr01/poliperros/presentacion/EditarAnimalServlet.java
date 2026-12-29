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

        FormularioAnimal formulario = new FormularioAnimal(req, id.getAsLong());
        Map<String, String> errores = formulario.validar(validador);

        if (!errores.isEmpty()) {
            req.setAttribute("errores", errores);
            mostrarFormulario(req, resp);
            return;
        }

        if (!actualizar(formulario.getAnimal())) {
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
}
