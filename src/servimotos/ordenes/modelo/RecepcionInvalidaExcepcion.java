package servimotos.ordenes.modelo;

public class RecepcionInvalidaExcepcion extends RuntimeException {
    public RecepcionInvalidaExcepcion(String motivo) {
        super(motivo);
    }
}
