package ec.edu.epn.gr01.poliperros.datos;

import ec.edu.epn.gr01.poliperros.negocio.Animal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

public class AnimalDAO {

    private final Connection conexion;

    public AnimalDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public long registrar(Animal animal) throws SQLException {

        String sql = """
                INSERT INTO animal (
                    nombre, especie, raza, edad, sexo,
                    tamanio, fecha_ingreso, origen_ingreso
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement sentencia = conexion.prepareStatement(
            sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, animal.getNombre());
            sentencia.setString(2, animal.getEspecie());
            sentencia.setString(3, animal.getRaza());
            sentencia.setObject(4, animal.getEdad(), Types.INTEGER);
            sentencia.setString(5, animal.getSexo());
            sentencia.setString(6, animal.getTamanio());
            sentencia.setObject(7, animal.getFechaIngreso(), Types.DATE);
            sentencia.setString(8, animal.getOrigenIngreso());

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el animal.");
            }

            try (ResultSet resultado = sentencia.getGeneratedKeys()) {

                if (resultado.next()) {
                    return resultado.getLong(1);
                }

                throw new SQLException(
                    "No se pudo obtener el identificador del animal."
                );
            }
        }
    }
}
