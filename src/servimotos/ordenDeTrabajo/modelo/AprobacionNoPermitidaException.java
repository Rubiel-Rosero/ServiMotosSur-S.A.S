package servimotos.ordenDeTrabajo.modelo;

// Se lanza cuando la cotizacion no se puede aprobar: o ya se vencio,
// o el cliente no aprobo ninguna linea.
public class AprobacionNoPermitidaException extends RuntimeException {

    public AprobacionNoPermitidaException(String motivo) {
        super(motivo);
    }
}
