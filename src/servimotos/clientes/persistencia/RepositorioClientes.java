package servimotos.clientes.persistencia;
import servimotos.clientes.modelo.Cliente;
import java.util.ArrayList;
import java.util.List;
// Guarda los clientes mientras el programa esta abierto.
public class RepositorioClientes {
    private List<Cliente> clientes = new ArrayList<>();

    // Devuelve null si nadie tiene ese documento.
    public Cliente buscar(String documento) {
        for (Cliente cliente : clientes) {
            if (cliente.getDocumento().equalsIgnoreCase(documento)) {
                return cliente;
            }
        }
        return null;
    }

    // Si el cliente ya esta en la lista no se agrega otra vez: se guardan
    // los cambios que se le hayan hecho, como una moto nueva.
    public void guardar(Cliente cliente) {
        if (!clientes.contains(cliente)) {
            clientes.add(cliente);
        }
    }

    public Cliente buscarPorPlaca(String placa) {
        for (Cliente cliente : clientes) {
            if (cliente.tieneMoto(placa)) {
                return cliente;
            }
        }
        return null;
    }

    public List<Cliente> listar() {
        return clientes;
    }
}
