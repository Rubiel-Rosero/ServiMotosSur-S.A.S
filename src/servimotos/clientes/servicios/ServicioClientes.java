package servimotos.clientes.servicios;

import servimotos.clientes.modelo.Autorizacion;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.ClienteNoRegistradoException;
import servimotos.clientes.modelo.ClienteYaRegistradoException;
import servimotos.clientes.modelo.MedioAutorizacion;
import servimotos.clientes.modelo.Motocicleta;
import servimotos.clientes.modelo.PlacaYaRegistradaException;
import servimotos.clientes.modelo.TipoCliente;
import servimotos.clientes.persistencia.RepositorioClientes;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

// Las reglas del negocio para registrar clientes y sus motos.
public class ServicioClientes {
    private RepositorioClientes repositorioClientes;

    public ServicioClientes(RepositorioClientes repositorioClientes) {
        this.repositorioClientes = repositorioClientes;
    }

    // Se llama antes de pedirle los datos al asesor, para no hacerlo escribir en
    // vano.
    public void verificarNuevoCliente(String documento) {
        Cliente existente = repositorioClientes.buscar(documento);
        if (existente != null) {
            throw new ClienteYaRegistradoException(existente);
        }
    }

    public Cliente registrarCliente(String documento, String nombre, String telefono, String direccion,
            TipoCliente tipo, String contactoFlota, Integer plazoDePagoDias) {
        Cliente c = new Cliente(documento, nombre, telefono, direccion, tipo, contactoFlota, plazoDePagoDias,
                LocalDate.now());
        repositorioClientes.guardar(c);
        return c;
    }

    public Cliente buscarCliente(String documento) {
        Cliente c = repositorioClientes.buscar(documento);
        if (c == null) {
            throw new ClienteNoRegistradoException(documento);
        }
        return c;
    }

    public Autorizacion registrarAutorizacion(String documento, MedioAutorizacion medio, List<String> finalidades) {
        Cliente c = buscarCliente(documento);
        Autorizacion a = c.registrarAutorizacion(medio, finalidades, LocalDate.now());
        repositorioClientes.guardar(c);
        return a;
    }

    // Una moto no puede estar a nombre de dos clientes.
    public Motocicleta registrarMotocicleta(String documento, String placa, String marca, String linea, int cilindraje,
            String color, String motor, String chasis) {
        Cliente c = repositorioClientes.buscar(documento);

        Cliente propietario = buscarPropietario(placa);
        if (propietario != null) {
            throw new PlacaYaRegistradaException(propietario);
        }

        Motocicleta m = new Motocicleta(placa, marca, linea, cilindraje, color, motor, chasis);
        c.agregarMotocicleta(m);
        repositorioClientes.guardar(c);
        return m;
    }

    // Le pregunta a cada cliente si esa placa es suya.
    private Cliente buscarPropietario(String placa) {
        for (Cliente c : repositorioClientes.listar()) {
            if (c.tieneMoto(placa)) {
                return c;
            }
        }
        return null;
    }

    // CU-03 criterio de busqueda
    public List<Cliente> buscar(String criterio) {
        List<Cliente> coincidencias = new ArrayList<>();
        for (Cliente c : repositorioClientes.listar()) {
            if (c.coincideCon(criterio)) {
                coincidencias.add(c);
            }
        }
        return coincidencias;
    }
    //la orden necesita saber de quien es la moto
    public Cliente buscarPorPlaca(String placa){
        return buscarPropietario(placa);
    }
}
