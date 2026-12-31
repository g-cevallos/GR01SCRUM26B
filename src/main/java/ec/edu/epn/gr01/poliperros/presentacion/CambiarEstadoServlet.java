package ec.edu.epn.gr01.poliperros.presentacion;

import ec.edu.epn.gr01.poliperros.datos.AnimalDAO;
import ec.edu.epn.gr01.poliperros.negocio.Animal;
import ec.edu.epn.gr01.poliperros.negocio.CambioEstado;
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

@WebServlet("/animales/estado")
public class CambiarEstadoServlet extends HttpServlet {

    private static final String RECURSO_BD = "java:comp/env/jdbc/poliperros";

    private final CambioEstado cambioEstado = new CambioEstado();
    private DataSource fuenteDatos;

    /** Lo usa Tomcat; la base de datos se obtiene en init. */
    public CambiarEstadoServlet() {
    }

    CambiarEstadoServlet(DataSource fuenteDatos) {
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
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        long id;
        try {
            id = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String estado = req.getParameter("estado");
        if (!cambioEstado.esEstadoValido(estado)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try (Connection conexion = fuenteDatos.getConnection()) {
            AnimalDAO animalDAO = new AnimalDAO(conexion);

            Optional<Animal> animal = animalDAO.buscarPorId(id);
            if (animal.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            if (faltaConfirmar(req, animal.get(), estado)) {
                resp.sendError(HttpServletResponse.SC_CONFLICT);
                return;
            }

            animalDAO.actualizarEstado(id, estado);
        } catch (SQLException e) {
            throw new ServletException("No se pudo cambiar el estado del animal.", e);
        }

        resp.sendRedirect(req.getContextPath() + "/animales");
    }

    /** La vista envía confirmado=true cuando el encargado acepta el cambio. */
    private boolean faltaConfirmar(HttpServletRequest req, Animal animal, String estado) {
        return cambioEstado.requiereConfirmacion(animal.getEstado(), estado)
            && !"true".equals(req.getParameter("confirmado"));
    }
}
