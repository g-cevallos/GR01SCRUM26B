package ec.edu.epn.gr01.poliperros.presentacion;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import javax.sql.DataSource;

public class CambiarEstadoServlet extends HttpServlet {

    public CambiarEstadoServlet() {
    }

    CambiarEstadoServlet(DataSource fuenteDatos) {
    }

    @Override
    public void init() throws ServletException {
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
    }
}
