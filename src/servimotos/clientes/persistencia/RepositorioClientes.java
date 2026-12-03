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

    public void guardar(Cliente cliente) {
        clientes.add(cliente);
    }

    public List<Cliente> listar() {
        return clientes;
    }
}
