package ec.edu.epn.gr01.poliperros.negocio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CambioEstadoTest {

    private final CambioEstado cambio = new CambioEstado();

    @Test
    void debePedirConfirmacionAlVolverDeAdoptadoADisponible() {
        assertTrue(cambio.requiereConfirmacion("Adoptado", "Disponible"));
    }

    @Test
    void noDebePedirConfirmacionAlIniciarUnProcesoDeAdopcion() {
        assertFalse(cambio.requiereConfirmacion(
            "Disponible", "En proceso de adopción"));
    }

    @Test
    void noDebePedirConfirmacionAlConcretarLaAdopcion() {
        assertFalse(cambio.requiereConfirmacion(
            "En proceso de adopción", "Adoptado"));
    }

    @Test
    void debeAceptarLosTresEstadosDelAnimal() {
        assertAll(
            () -> assertTrue(cambio.esEstadoValido("Disponible")),
            () -> assertTrue(cambio.esEstadoValido("En proceso de adopción")),
            () -> assertTrue(cambio.esEstadoValido("Adoptado"))
        );
    }

    @Test
    void debeRechazarUnEstadoDesconocidoOAusente() {
        assertAll(
            () -> assertFalse(cambio.esEstadoValido("Perdido")),
            () -> assertFalse(cambio.esEstadoValido("")),
            () -> assertFalse(cambio.esEstadoValido(null))
        );
    }
}
