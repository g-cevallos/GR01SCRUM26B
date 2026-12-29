package ec.edu.epn.gr01.poliperros.presentacion;

import ec.edu.epn.gr01.poliperros.datos.AnimalDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/** Catálogo público de animales disponibles; no requiere iniciar sesión. */
@WebServlet("/catalogo")
public class CatalogoServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/catalogo.jsp";
    private static final String RECURSO_BD = "java:comp/env/jdbc/poliperros";

    private DataSource fuenteDatos;

    /** Lo usa Tomcat; la base de datos se obtiene en init. */
    public CatalogoServlet() {
    }

    CatalogoServlet(DataSource fuenteDatos) {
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

        try (Connection conexion = fuenteDatos.getConnection()) {
            req.setAttribute("animales", new AnimalDAO(conexion).listarDisponibles());
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar el catálogo.", e);
        }

        req.getRequestDispatcher(VISTA).forward(req, resp);
    }
}
