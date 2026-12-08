package servimotos.ordenes.modelo;

// Se lanza en el CU-16 cuando se intenta cerrar una orden o registrar avance
// sobre trabajos sin aprobar por el cliente o servicios aprobados sin terminar.
public class TrabajoSinAprobarException extends RuntimeException {
    public TrabajoSinAprobarException(String motivo) {
        super(motivo);
    }
}
