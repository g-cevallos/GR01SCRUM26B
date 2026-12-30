package ec.edu.epn.gr01.poliperros.negocio;

/** Reglas para cambiar el estado de un animal. */
public class CambioEstado {

    private static final String ADOPTADO = "Adoptado";
    private static final String DISPONIBLE = "Disponible";

    /** Un animal adoptado que regresa exige confirmar antes de guardar. */
    public boolean requiereConfirmacion(String estadoActual, String estadoNuevo) {
        return ADOPTADO.equals(estadoActual) && DISPONIBLE.equals(estadoNuevo);
    }

    public boolean esEstadoValido(String estado) {
        return false;
    }
}
