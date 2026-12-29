package ec.edu.epn.gr01.poliperros.negocio;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorAnimalTest {

    private static final LocalDate FECHA_INGRESO = LocalDate.of(2026, 1, 15);

    private static final LocalDate HOY = LocalDate.of(2026, 6, 15);

    private final ValidadorAnimal validador = new ValidadorAnimal(
        Clock.fixed(HOY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC)
    );

    @Test
    void debeAceptarAnimalSoloConDatosObligatorios() {
        Animal animal = new Animal(
            "Max", "Perro", null, null,
            "Macho", "Grande", FECHA_INGRESO, null
        );

        assertTrue(validador.validar(animal).isEmpty());
    }

    @Test
    void debeIndicarCadaDatoObligatorioQueFalta() {
        Map<String, String> errores = validador.validar(new Animal());

        assertEquals(
            List.of("nombre", "especie", "sexo", "tamanio", "fechaIngreso"),
            List.copyOf(errores.keySet())
        );
    }

    @Test
    void debeIndicarSoloElDatoQueFalta() {
        Animal animal = new Animal(
            null, "Perro", null, null,
            "Macho", "Grande", FECHA_INGRESO, null
        );

        assertEquals(
            Map.of("nombre", "El nombre es obligatorio."),
            validador.validar(animal)
        );
    }

    @Test
    void debeConsiderarFaltanteUnTextoEnBlanco() {
        Animal animal = new Animal(
            "Max", "   ", null, null,
            "Macho", "Grande", FECHA_INGRESO, null
        );

        assertEquals(
            Map.of("especie", "La especie es obligatoria."),
            validador.validar(animal)
        );
    }

    @Test
    void debeRechazarFechaDeIngresoFutura() {
        assertEquals(
            Map.of("fechaIngreso",
                "La fecha de ingreso no puede ser posterior a hoy. Corríjala."),
            validador.validar(animalIngresadoEl(HOY.plusDays(1)))
        );
    }

    @Test
    void debeAceptarFechaDeIngresoDeHoy() {
        assertTrue(validador.validar(animalIngresadoEl(HOY)).isEmpty());
    }

    @Test
    void debeRechazarEdadNegativa() {
        assertEquals(
            Map.of("edad", "La edad no puede ser negativa."),
            validador.validar(animalConEdad(-1))
        );
    }

    @Test
    void debeAceptarEdadCero() {
        assertTrue(validador.validar(animalConEdad(0)).isEmpty());
    }

    private Animal animalConEdad(int edad) {
        return new Animal(
            "Max", "Perro", null, edad,
            "Macho", "Grande", FECHA_INGRESO, null
        );
    }

    private Animal animalIngresadoEl(LocalDate fecha) {
        return new Animal(
            "Max", "Perro", null, null,
            "Macho", "Grande", fecha, null
        );
    }
}
