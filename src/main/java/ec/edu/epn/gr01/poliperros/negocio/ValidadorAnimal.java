package ec.edu.epn.gr01.poliperros.negocio;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reglas que debe cumplir un animal antes de registrarse. */
public class ValidadorAnimal {

    private final Clock reloj;

    public ValidadorAnimal() {
        this(Clock.systemDefaultZone());
    }

    /** Permite fijar la fecha actual en las pruebas. */
    ValidadorAnimal(Clock reloj) {
        this.reloj = reloj;
    }

    /** Devuelve campo -> mensaje de error; vacío si el animal es válido. */
    public Map<String, String> validar(Animal animal) {
        Map<String, String> errores = new LinkedHashMap<>();

        exigirTexto(errores, "nombre", animal.getNombre(), "El nombre es obligatorio.");
        exigirTexto(errores, "especie", animal.getEspecie(), "La especie es obligatoria.");
        exigirTexto(errores, "sexo", animal.getSexo(), "El sexo es obligatorio.");
        exigirTexto(errores, "tamanio", animal.getTamanio(), "El tamaño es obligatorio.");
        validarFechaIngreso(errores, animal.getFechaIngreso());
        validarEdad(errores, animal.getEdad());

        return errores;
    }

    private void exigirTexto(Map<String, String> errores, String campo,
                             String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            errores.put(campo, mensaje);
        }
    }

    private void validarFechaIngreso(Map<String, String> errores, LocalDate fecha) {
        if (fecha == null) {
            errores.put("fechaIngreso", "La fecha de ingreso es obligatoria.");
        } else if (fecha.isAfter(LocalDate.now(reloj))) {
            errores.put("fechaIngreso",
                "La fecha de ingreso no puede ser posterior a hoy. Corríjala.");
        }
    }

    /** La edad es opcional, pero no puede ser negativa. */
    private void validarEdad(Map<String, String> errores, Integer edad) {
        if (edad != null && edad < 0) {
            errores.put("edad", "La edad no puede ser negativa.");
        }
    }
}
