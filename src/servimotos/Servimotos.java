package servimotos;

import java.util.Scanner;

import servimotos.administracion.controlador.ControladorSesion;
import servimotos.administracion.persistencia.RepositorioEmpleado;
import servimotos.administracion.servicios.ServicioAdministracion;
import servimotos.administracion.vista.VistaSesion;
import servimotos.clientes.controlador.ControladorClientes;
import servimotos.clientes.persistencia.RepositorioClientes;
import servimotos.clientes.servicios.ServicioClientes;
import servimotos.clientes.vista.VistaClientes;
import servimotos.datosArranque.DatosArranque;

public class Servimotos {

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);

        RepositorioEmpleado repositorioEmpleado = new RepositorioEmpleado();
        RepositorioClientes repositorioClientes = new RepositorioClientes();

        DatosArranque datosArranque = new DatosArranque(repositorioEmpleado);
        datosArranque.cargarDatosDeArranque();

        ServicioAdministracion servicioAdministracion = new ServicioAdministracion(repositorioEmpleado);
        ControladorSesion controladorSesion = new ControladorSesion(servicioAdministracion);
        VistaSesion vistaSesion = new VistaSesion(controladorSesion, teclado);

        ServicioClientes servicioClientes = new ServicioClientes(repositorioClientes);
        ControladorClientes controladorClientes = new ControladorClientes(servicioClientes);
        VistaClientes vistaClientes = new VistaClientes(controladorClientes, teclado);

        VistaPrincipal vistaPrincipal = new VistaPrincipal(teclado, vistaSesion, vistaClientes);
        vistaPrincipal.iniciar();
    }
}
