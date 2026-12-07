package servimotos.clientes.modelo;

// CU02: se lanza cuando se busca un cliente que no existe.
public class ClienteNoRegistradoException extends RuntimeException {
    public ClienteNoRegistradoException(String documento) {
        super("Cliente no registrado: " + documento);
    }
}