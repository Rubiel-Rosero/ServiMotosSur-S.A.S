package servimotos.clientes.servicios;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.ClienteYaRegistradoException;
import servimotos.clientes.modelo.TipoCliente;
import servimotos.clientes.persistencia.RepositorioClientes;
import java.time.LocalDate;
// Las reglas del negocio para registrar clientes.
public class ServicioClientes {
    private RepositorioClientes repositorioClientes;

    public ServicioClientes(RepositorioClientes repositorioClientes) {
        this.repositorioClientes = repositorioClientes;
    }

    // Se llama antes de pedirle los datos al asesor, para no hacerlo escribir en vano.
    public void verificarNuevoCliente(String documento) {
        Cliente existente = repositorioClientes.buscar(documento);
        if (existente != null) {
            throw new ClienteYaRegistradoException(existente);
        }
    }

    public Cliente registrarCliente(String documento, String nombre, String telefono, String direccion, TipoCliente tipo, String contactoFlota, Integer plazoDePagoDias) {
        Cliente c = new Cliente(documento, nombre, telefono, direccion, tipo, contactoFlota, plazoDePagoDias, LocalDate.now());
        repositorioClientes.guardar(c);
        return c;
    }
}
