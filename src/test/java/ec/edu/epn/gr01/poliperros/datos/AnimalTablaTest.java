package ec.edu.epn.gr01.poliperros.datos;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTablaTest {

    @Test
    void debeRegistrarAnimalConDatosObligatorios() throws Exception {

        String script = Files.readString(
            Path.of("db", "001_crear_animal.sql")
        );

        try (Connection conexion = DriverManager.getConnection(
            "jdbc:h2:mem:poliperros;MODE=MySQL", "sa", "");
             Statement sentencia = conexion.createStatement()) {

            sentencia.execute(script);

            sentencia.executeUpdate("""
                    INSERT INTO animal
                        (nombre, especie, sexo, tamanio, fecha_ingreso)
                    VALUES
                        ('Luna', 'Perro', 'Hembra', 'Mediano', '2026-12-28')
                    """);

            try (ResultSet resultado = sentencia.executeQuery(
                "SELECT * FROM animal")) {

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
