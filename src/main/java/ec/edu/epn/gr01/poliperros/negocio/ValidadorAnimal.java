package ec.edu.epn.gr01.poliperros.negocio;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class ValidadorAnimal {

    public Map<String, String> validar(Animal animal) {
        Map<String, String> errores = new LinkedHashMap<>();

        if (animal.getNombre() == null || animal.getNombre().isBlank()) {
            errores.put("nombre", "El nombre es obligatorio.");
        }
        if (animal.getEspecie() == null || animal.getEspecie().isBlank()) {
            errores.put("especie", "La especie es obligatoria.");
        }
        if (animal.getSexo() == null || animal.getSexo().isBlank()) {
            errores.put("sexo", "El sexo es obligatorio.");
        }
        if (animal.getTamanio() == null || animal.getTamanio().isBlank()) {
            errores.put("tamanio", "El tamaño es obligatorio.");
        }
        if (animal.getFechaIngreso() == null) {
            errores.put("fechaIngreso", "La fecha de ingreso es obligatoria.");
        } else if (animal.getFechaIngreso().isAfter(LocalDate.now())) {
            errores.put("fechaIngreso",
                "La fecha de ingreso no puede ser posterior a hoy. Corríjala.");
        }
        if (animal.getEdad() != null && animal.getEdad() < 0) {
            errores.put("edad", "La edad no puede ser negativa.");
        }

        return errores;
    }
}
