package ec.edu.epn.gr01.poliperros.presentacion;

import ec.edu.epn.gr01.poliperros.negocio.Animal;
import ec.edu.epn.gr01.poliperros.negocio.ValidadorAnimal;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Datos de un animal que llegan del formulario de registro o de edición. */
class FormularioAnimal {

    private final Map<String, String> erroresDeFormato = new LinkedHashMap<>();
    private final Animal animal;

    /** El ID es null si el animal todavía no está registrado. */
    FormularioAnimal(HttpServletRequest req, Long id) {
        animal = new Animal(
            id,
            leerTexto(req, "nombre"),
            leerTexto(req, "especie"),
            leerTexto(req, "raza"),
            leerEdad(req),
            leerTexto(req, "sexo"),
            leerTexto(req, "tamanio"),
            leerFechaIngreso(req),
            leerTexto(req, "origenIngreso"),
            null // El estado no viene del formulario ni se guarda con estos datos.
        );
    }

    Animal getAnimal() {
        return animal;
    }

    /** Devuelve campo -> mensaje de error; vacío si se puede guardar. */
    Map<String, String> validar(ValidadorAnimal validador) {
        Map<String, String> errores = validador.validar(animal);
        // Un dato mal escrito no debe informarse como faltante.
        errores.putAll(erroresDeFormato);
        return errores;
    }

    private Integer leerEdad(HttpServletRequest req) {
        String edad = leerTexto(req, "edad");
        try {
            return edad == null ? null : Integer.valueOf(edad);
        } catch (NumberFormatException e) {
            erroresDeFormato.put("edad", "La edad debe ser un número entero.");
            return null;
        }
    }

    private LocalDate leerFechaIngreso(HttpServletRequest req) {
        String fecha = leerTexto(req, "fechaIngreso");
        try {
            return fecha == null ? null : LocalDate.parse(fecha);
        } catch (DateTimeParseException e) {
            erroresDeFormato.put("fechaIngreso", "La fecha de ingreso no es válida.");
            return null;
        }
    }

    /** Un campo vacío o ausente es un dato sin completar: null. */
    private String leerTexto(HttpServletRequest req, String campo) {
        String valor = req.getParameter(campo);
        return valor == null || valor.isBlank() ? null : valor;
    }
}
