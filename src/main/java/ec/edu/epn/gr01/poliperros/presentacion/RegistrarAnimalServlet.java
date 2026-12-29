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
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

@WebServlet("/animales/registrar")
public class RegistrarAnimalServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/registrarAnimal.jsp";
    private static final String RECURSO_BD = "java:comp/env/jdbc/poliperros";

    private final ValidadorAnimal validador = new ValidadorAnimal();
    private DataSource fuenteDatos;

    /** Lo usa Tomcat; la base de datos se obtiene en init. */
    public RegistrarAnimalServlet() {
    }

    RegistrarAnimalServlet(DataSource fuenteDatos) {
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

        mostrarFormulario(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        FormularioAnimal formulario = new FormularioAnimal(req, null);
        Map<String, String> errores = formulario.validar(validador);

        if (!errores.isEmpty()) {
            req.setAttribute("errores", errores);
            mostrarFormulario(req, resp);
            return;
        }

        long id = registrar(formulario.getAnimal());
        resp.sendRedirect(req.getContextPath() + "/animales/registrar?id=" + id);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

        req.getRequestDispatcher(VISTA).forward(req, resp);
    }

    private long registrar(Animal animal) throws ServletException {
        try (Connection conexion = fuenteDatos.getConnection()) {
            return new AnimalDAO(conexion).registrar(animal);
        } catch (SQLException e) {
            throw new ServletException("No se pudo registrar el animal.", e);
        }
    }
}
