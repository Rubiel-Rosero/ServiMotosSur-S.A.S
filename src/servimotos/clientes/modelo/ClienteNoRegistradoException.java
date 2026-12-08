package servimotos.clientes.modelo;

public class ClienteNoRegistradoException extends RuntimeException {
    private final String documento;

    public ClienteNoRegistradoException(String documento) {
        super("No existe un cliente con el documento " + documento);
        this.documento = documento;
    }

    public String getDocumento() {
        return documento;
    }
}
