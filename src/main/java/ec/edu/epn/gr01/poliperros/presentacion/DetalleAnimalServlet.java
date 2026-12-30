package ec.edu.epn.gr01.poliperros.presentacion;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;

public class DetalleAnimalServlet extends HttpServlet {

    DetalleAnimalServlet(DataSource fuenteDatos) {
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        // Implementación pendiente para la fase Green.
    }
}
