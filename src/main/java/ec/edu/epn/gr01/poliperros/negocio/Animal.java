package ec.edu.epn.gr01.poliperros.negocio;

import java.time.LocalDate;

public class Animal {

    private static final String ESTADO_INICIAL = "Disponible";

    private Long id;
    private String nombre;
    private String especie;
    private String raza;
    private Integer edad;
    private String sexo;
    private String tamanio;
    private LocalDate fechaIngreso;
    private String origenIngreso;
    private String estado = ESTADO_INICIAL;

    public Animal() {
    }

    public Animal(String nombre, String especie, String raza,
                  Integer edad, String sexo, String tamanio,
                  LocalDate fechaIngreso, String origenIngreso) {

        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.edad = edad;
        this.sexo = sexo;
        this.tamanio = tamanio;
        this.fechaIngreso = fechaIngreso;
        this.origenIngreso = origenIngreso;
    }

    /** Animal ya guardado: con el ID y el estado que tiene en la base. */
    public Animal(Long id, String nombre, String especie, String raza,
                  Integer edad, String sexo, String tamanio,
                  LocalDate fechaIngreso, String origenIngreso, String estado) {

        this(nombre, especie, raza, edad, sexo, tamanio,
            fechaIngreso, origenIngreso);
        this.id = id;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public String getRaza() {
        return raza;
    }

    public Integer getEdad() {
        return edad;
    }

    public String getSexo() {
        return sexo;
    }

    public String getTamanio() {
        return tamanio;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public String getOrigenIngreso() {
        return origenIngreso;
    }

    public String getEstado() {
        return estado;
    }
}
