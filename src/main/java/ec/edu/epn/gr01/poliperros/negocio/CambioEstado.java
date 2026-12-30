package ec.edu.epn.gr01.poliperros.negocio;

/** Reglas para cambiar el estado de un animal. */
public class CambioEstado {

    private static final String ADOPTADO = "Adoptado";
    private static final String DISPONIBLE = "Disponible";
    private static final String EN_PROCESO = "En proceso de adopción";

    /** Un animal adoptado que regresa exige confirmar antes de guardar. */
    public boolean requiereConfirmacion(String estadoActual, String estadoNuevo) {
        return ADOPTADO.equals(estadoActual) && DISPONIBLE.equals(estadoNuevo);
    }

    public boolean esEstadoValido(String estado) {
        return DISPONIBLE.equals(estado)
            || EN_PROCESO.equals(estado)
            || ADOPTADO.equals(estado);
    }
}
