package ec.edu.epn.gr01.poliperros.negocio;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {

    private static final LocalDate FECHA_INGRESO =
        LocalDate.of(2026, 12, 28);

    @Test
    void debeInicializarAnimalComoDisponible() {
        Animal animal = new Animal();

        assertEquals("Disponible", animal.getEstado());
    }

    @Test
    void debeAlmacenarLosDatosDelAnimal() {
        Animal animal = new Animal(
            "Luna", "Perro", "Mestizo", 3,
            "Hembra", "Mediano", FECHA_INGRESO, "Rescate"
        );

        assertAll(
            () -> assertEquals("Luna", animal.getNombre()),
            () -> assertEquals("Perro", animal.getEspecie()),
            () -> assertEquals("Mestizo", animal.getRaza()),
            () -> assertEquals(3, animal.getEdad()),
            () -> assertEquals("Hembra", animal.getSexo()),
            () -> assertEquals("Mediano", animal.getTamanio()),
            () -> assertEquals(FECHA_INGRESO, animal.getFechaIngreso()),
            () -> assertEquals("Rescate", animal.getOrigenIngreso()),
            () -> assertEquals("Disponible", animal.getEstado())
        );
    }

    @Test
    void debePermitirDatosOpcionalesNulos() {
        Animal animal = new Animal(
            "Luna", "Perro", null, null,
            "Hembra", "Mediano", FECHA_INGRESO, null
        );

        assertAll(
            () -> assertNull(animal.getRaza()),
            () -> assertNull(animal.getEdad()),
            () -> assertNull(animal.getOrigenIngreso())
        );
    }
}
