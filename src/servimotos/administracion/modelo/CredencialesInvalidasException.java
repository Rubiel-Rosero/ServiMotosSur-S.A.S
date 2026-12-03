package servimotos.administracion.modelo;

public class CredencialesInvalidasException  extends RuntimeException {
    public CredencialesInvalidasException(String message) {
        super("Credenciales inválidas: " + message);
    }
}
