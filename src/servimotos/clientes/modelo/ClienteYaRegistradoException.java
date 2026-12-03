package servimotos.clientes.modelo;
// Se lanza cuando el documento ya pertenece a otro cliente.
// Lleva adentro ese cliente para poder mostrarselo al asesor.
public class ClienteYaRegistradoException extends RuntimeException {
    private Cliente existente;

    public ClienteYaRegistradoException(Cliente existente) {
        super("El documento ya esta registrado a nombre de " + existente);
        this.existente = existente;
    }

    public Cliente getExistente() {
        return existente;
    }
}
