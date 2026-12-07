package servimotos.ordenes.modelo;
import servimotos.clientes.modelo.Cliente;
//Rn-24: sin autorizacion de tratamiento de datos no se le puede abrir una orden al cliente
public class AutorizacionNoVigenteExcepcion extends RuntimeException{
    private Cliente cliente;

    public AutorizacionNoVigenteExcepcion(Cliente cliente){
        super("El cliente " + cliente.getDocumento() + " no tiene autorizacion vigente");
        this.cliente = cliente;
    }

    public Cliente getCliente(){
        return cliente;
    }
}
