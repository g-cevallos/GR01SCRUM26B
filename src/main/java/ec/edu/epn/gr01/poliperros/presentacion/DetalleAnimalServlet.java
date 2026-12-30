package ec.edu.epn.gr01.poliperros.presentacion;

import ec.edu.epn.gr01.poliperros.datos.AnimalDAO;
import ec.edu.epn.gr01.poliperros.negocio.Animal;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

@WebServlet("/catalogo/detalle")
public class DetalleAnimalServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/detalleAnimal.jsp";
    private static final String RECURSO_BD = "java:comp/env/jdbc/poliperros";

    private DataSource fuenteDatos;

    public DetalleAnimalServlet() {
    }

    DetalleAnimalServlet(DataSource fuenteDatos) {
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

        long id;
        try {
            id = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Optional<Animal> resultado;
        try (Connection conexion = fuenteDatos.getConnection()) {
            resultado = new AnimalDAO(conexion).buscarPorId(id);
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar el detalle del animal.", e);
        }

        if (resultado.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Animal animal = resultado.get();
        if (!"Disponible".equals(animal.getEstado())) {
            resp.sendRedirect(req.getContextPath() + "/catalogo?aviso=animal-no-disponible");
            return;
        }

        req.setAttribute("animal", animal);
        req.getRequestDispatcher(VISTA).forward(req, resp);
    }
}
