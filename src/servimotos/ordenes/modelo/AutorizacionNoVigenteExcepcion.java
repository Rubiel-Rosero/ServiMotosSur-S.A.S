package servimotos.ordenes.modelo;

import servimotos.clientes.modelo.Cliente;

public class AutorizacionNoVigenteExcepcion extends RuntimeException {
    private final Cliente cliente;

    public AutorizacionNoVigenteExcepcion(Cliente cliente) {
        super("El cliente no tiene una autorizacion vigente");
        this.cliente = cliente;
    }

    public Cliente getCliente() {
        return cliente;
    }
}
