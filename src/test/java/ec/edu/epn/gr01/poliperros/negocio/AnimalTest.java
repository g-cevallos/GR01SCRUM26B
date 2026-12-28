package ec.edu.epn.gr01.poliperros.negocio;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {

    @Test
    void debeInicializarAnimalComoDisponible() {
        Animal animal = new Animal();

        assertEquals("Disponible", animal.getEstado());
    }

    @Test
    void debeAlmacenarLosDatosDelAnimal() {
        LocalDate fechaIngreso = LocalDate.of(2026, 12, 28);

        Animal animal = new Animal(
            "Luna", "Perro", "Mestizo", 3,
            "Hembra", "Mediano", fechaIngreso, "Rescate"
        );

        assertAll(
            () -> assertEquals("Luna", animal.getNombre()),
            () -> assertEquals("Perro", animal.getEspecie()),
            () -> assertEquals("Mestizo", animal.getRaza()),
            () -> assertEquals(3, animal.getEdad()),
            () -> assertEquals("Hembra", animal.getSexo()),
            () -> assertEquals("Mediano", animal.getTamanio()),
            () -> assertEquals(fechaIngreso, animal.getFechaIngreso()),
            () -> assertEquals("Rescate", animal.getOrigenIngreso()),
            () -> assertEquals("Disponible", animal.getEstado())
        );
    }

    @Test
    void debePermitirDatosOpcionalesNulos() {
        Animal animal = new Animal(
            "Luna", "Perro", null, null,
            "Hembra", "Mediano", LocalDate.now(), null
        );

        assertAll(
            () -> assertNull(animal.getRaza()),
            () -> assertNull(animal.getEdad()),
            () -> assertNull(animal.getOrigenIngreso())
        );
    }
}
