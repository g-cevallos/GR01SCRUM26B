package ec.edu.epn.gr01.poliperros.negocio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnimalTest {

    @Test
    void debeInicializarAnimalComoDisponible() {
        Animal animal = new Animal();

        assertEquals("Disponible", animal.getEstado());
    }
}
