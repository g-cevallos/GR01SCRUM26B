package ec.edu.epn.gr01.poliperros.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EstadoSistemaTest {
    @Test
    void informaQueElSistemaEstaDisponible() {
        assertEquals("Poliperros OK", new EstadoSistema().mensaje());
    }
}
