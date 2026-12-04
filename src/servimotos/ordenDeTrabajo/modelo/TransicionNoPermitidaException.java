package servimotos.ordenDeTrabajo.modelo;

// Se lanza cuando se le pide a la orden un cambio que su estado actual no permite.
public class TransicionNoPermitidaException extends RuntimeException {

    private EstadoOrden estadoActual;
    private String accion;

    public TransicionNoPermitidaException(EstadoOrden estadoActual, String accion) {
        super("Una orden en estado " + estadoActual + " no se puede " + accion);
        this.estadoActual = estadoActual;
        this.accion = accion;
    }

    public EstadoOrden getEstadoActual() { return estadoActual; }
    public String getAccion() { return accion; }
}
