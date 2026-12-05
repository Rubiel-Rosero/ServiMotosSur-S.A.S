package servimotos.clientes.controlador;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.Motocicleta;
import servimotos.clientes.modelo.TipoCliente;
import servimotos.clientes.servicios.ServicioClientes;
import java.util.List;
// Puente entre lo que el asesor escribe y las reglas del negocio.
public class ControladorClientes {
    private ServicioClientes servicioClientes;

    public ControladorClientes(ServicioClientes servicioClientes) {
        this.servicioClientes = servicioClientes;
    }

    public void verificarNuevoCliente(String documento) {
        servicioClientes.verificarNuevoCliente(documento);
    }

    public Cliente registrarCliente(String documento, String nombre, String telefono, String direccion, TipoCliente tipo, String contactoFlota, Integer plazoDePagoDias) {
        return servicioClientes.registrarCliente(documento, nombre, telefono, direccion, tipo, contactoFlota, plazoDePagoDias);
    }

    public Motocicleta registrarMotocicleta(String documento, String placa, String marca, String linea, int cilindraje, String color, String motor, String chasis) {
        return servicioClientes.registrarMotocicleta(documento, placa, marca, linea, cilindraje, color, motor, chasis);
    }

    public List<Cliente> buscar(String criterio){
        return servicioClientes.buscar(criterio);
    }
}
