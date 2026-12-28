package ec.edu.epn.gr01.poliperros.negocio;

public class Animal {

    private static final String ESTADO_INICIAL = "Disponible";

    private String estado = ESTADO_INICIAL;

    public String getEstado() {
        return estado;
    }
}
