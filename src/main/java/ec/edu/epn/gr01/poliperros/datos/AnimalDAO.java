package ec.edu.epn.gr01.poliperros.datos;

import ec.edu.epn.gr01.poliperros.negocio.Animal;

import java.sql.Connection;
import java.sql.SQLException;

public class AnimalDAO {

    private final Connection conexion;

    public AnimalDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public long registrar(Animal animal) throws SQLException {
        return 0;
    }
}
