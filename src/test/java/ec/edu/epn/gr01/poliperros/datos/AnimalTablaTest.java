package ec.edu.epn.gr01.poliperros.datos;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTablaTest {

    private static final Path SCRIPT_SQL =
        Path.of("db", "001_crear_animal.sql");

    private static final String URL_BD =
        "jdbc:h2:mem:poliperros;MODE=MySQL";

    private void crearTabla(Statement sentencia)
        throws IOException, SQLException {

        sentencia.execute(Files.readString(SCRIPT_SQL));
    }

    @Test
    void debeRegistrarAnimalConDatosObligatorios() throws Exception {

        try (Connection conexion = DriverManager.getConnection(
            URL_BD, "sa", "");
             Statement sentencia = conexion.createStatement()) {

            crearTabla(sentencia);

            sentencia.executeUpdate("""
                    INSERT INTO animal
                        (nombre, especie, sexo, tamanio, fecha_ingreso)
                    VALUES
                        ('Luna', 'Perro', 'Hembra', 'Mediano', '2026-12-28')
                    """);

            try (ResultSet resultado = sentencia.executeQuery("""
                    SELECT id, nombre, especie, estado, raza, edad, origen_ingreso
                    FROM animal
                    """)) {

                assertTrue(resultado.next());

                assertAll(
                    () -> assertTrue(resultado.getLong("id") > 0),
                    () -> assertEquals("Luna", resultado.getString("nombre")),
                    () -> assertEquals("Perro", resultado.getString("especie")),
                    () -> assertEquals("Disponible", resultado.getString("estado")),
                    () -> assertNull(resultado.getString("raza")),
                    () -> assertNull(resultado.getObject("edad")),
                    () -> assertNull(resultado.getString("origen_ingreso"))
                );
            }
        }
    }
}
