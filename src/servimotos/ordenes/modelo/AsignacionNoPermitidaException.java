package servimotos.ordenes.modelo;

// Se lanza en el CU-11 cuando la asignacion rompe RN-11 o RN-12
// (bahia ocupada, trabajo de motor fuera de la bahia 5, o aprendiz sin supervisor).
public class AsignacionNoPermitidaException extends RuntimeException {
    public AsignacionNoPermitidaException(String motivo) {
        super(motivo);
    }
}
