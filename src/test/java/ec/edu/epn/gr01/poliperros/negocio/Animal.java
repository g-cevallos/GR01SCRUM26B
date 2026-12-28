package ec.edu.epn.gr01.poliperros.negocio;

import java.time.LocalDate;

public class Animal {

    private static final String ESTADO_INICIAL = "Disponible";

    private String estado = ESTADO_INICIAL;

    public Animal() {
    }

    public Animal(String nombre, String especie, String raza,
                  Integer edad, String sexo, String tamanio,
                  LocalDate fechaIngreso, String origenIngreso) {
    }

    public String getNombre() {
        return null;
    }

    public String getEspecie() {
        return null;
    }

    public String getRaza() {
        return null;
    }

    public Integer getEdad() {
        return null;
    }

    public String getSexo() {
        return null;
    }

    public String getTamanio() {
        return null;
    }

    public LocalDate getFechaIngreso() {
        return null;
    }

    public String getOrigenIngreso() {
        return null;
    }

    public String getEstado() {
        return estado;
    }
}
