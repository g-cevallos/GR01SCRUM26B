package ec.edu.epn.gr01.poliperros.datos;

import ec.edu.epn.gr01.poliperros.negocio.Animal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AnimalDAO {

    /** Columnas que necesita leerAnimal. */
    private static final String SQL_SELECCIONAR = """
            SELECT id, nombre, especie, raza, edad, sexo,
                   tamanio, fecha_ingreso, origen_ingreso, estado
            FROM animal
            """;

    private static final String SQL_LISTAR =
        SQL_SELECCIONAR + "ORDER BY id";

    private static final String SQL_LISTAR_DISPONIBLES =
        SQL_SELECCIONAR + "WHERE estado = 'Disponible' ORDER BY id";

    private static final String SQL_BUSCAR_POR_ID =
        SQL_SELECCIONAR + "WHERE id = ?";

    private static final String SQL_REGISTRAR = """
            INSERT INTO animal (
                nombre, especie, raza, edad, sexo,
                tamanio, fecha_ingreso, origen_ingreso
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE animal
            SET nombre = ?, especie = ?, raza = ?, edad = ?, sexo = ?,
                tamanio = ?, fecha_ingreso = ?, origen_ingreso = ?
            WHERE id = ?
            """;

    private static final String SQL_ACTUALIZAR_ESTADO =
        "UPDATE animal SET estado = ? WHERE id = ?";

    private final Connection conexion;

    public AnimalDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public long registrar(Animal animal) throws SQLException {

        try (PreparedStatement sentencia = conexion.prepareStatement(
            SQL_REGISTRAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(sentencia, animal);

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el animal.");
            }

            return obtenerIdGenerado(sentencia);
        }
    }

    public List<Animal> listar() throws SQLException {

        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {

            List<Animal> animales = new ArrayList<>();
            while (resultado.next()) {
                animales.add(leerAnimal(resultado));
            }
            return animales;
        }
    }

    public List<Animal> listarDisponibles() throws SQLException {

        try (PreparedStatement sentencia = conexion.prepareStatement(
                 SQL_LISTAR_DISPONIBLES);
             ResultSet resultado = sentencia.executeQuery()) {

            List<Animal> animales = new ArrayList<>();
            while (resultado.next()) {
                animales.add(leerAnimal(resultado));
            }
            return animales;
        }
    }

    /** Vacío si no existe un animal con ese ID. */
    public Optional<Animal> buscarPorId(long id) throws SQLException {

        try (PreparedStatement sentencia = conexion.prepareStatement(
            SQL_BUSCAR_POR_ID)) {

            sentencia.setLong(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next()
                    ? Optional.of(leerAnimal(resultado))
                    : Optional.empty();
            }
        }
    }

    /**
     * Guarda los datos del animal, pero no su estado, que solo cambia con
     * actualizarEstado. Devuelve false si no existe un animal con ese ID.
     */
    public boolean actualizar(Animal animal) throws SQLException {

        try (PreparedStatement sentencia = conexion.prepareStatement(
            SQL_ACTUALIZAR)) {

            asignarParametros(sentencia, animal);
            sentencia.setLong(9, animal.getId());

            return sentencia.executeUpdate() == 1;
        }
    }

    /** Devuelve false si no existe un animal con ese ID. */
    public boolean actualizarEstado(long id, String estado) throws SQLException {

        try (PreparedStatement sentencia = conexion.prepareStatement(
            SQL_ACTUALIZAR_ESTADO)) {

            sentencia.setString(1, estado);
            sentencia.setLong(2, id);

            return sentencia.executeUpdate() == 1;
        }
    }

    private Animal leerAnimal(ResultSet fila) throws SQLException {
        return new Animal(
            fila.getLong("id"),
            fila.getString("nombre"),
            fila.getString("especie"),
            fila.getString("raza"),
            fila.getObject("edad", Integer.class),
            fila.getString("sexo"),
            fila.getString("tamanio"),
            fila.getObject("fecha_ingreso", LocalDate.class),
            fila.getString("origen_ingreso"),
            fila.getString("estado")
        );
    }

    private void asignarParametros(PreparedStatement sentencia, Animal animal)
        throws SQLException {

        sentencia.setString(1, animal.getNombre());
        sentencia.setString(2, animal.getEspecie());
        sentencia.setString(3, animal.getRaza());
        sentencia.setObject(4, animal.getEdad(), Types.INTEGER);
        sentencia.setString(5, animal.getSexo());
        sentencia.setString(6, animal.getTamanio());
        sentencia.setObject(7, animal.getFechaIngreso(), Types.DATE);
        sentencia.setString(8, animal.getOrigenIngreso());
    }

    private long obtenerIdGenerado(PreparedStatement sentencia)
        throws SQLException {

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
