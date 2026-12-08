package servimotos;

import java.util.Scanner;

import servimotos.administracion.controlador.ControladorSesion;
import servimotos.administracion.persistencia.RepositorioEmpleado;
import servimotos.administracion.servicios.ServicioAdministracion;
import servimotos.administracion.vista.VistaSesion;
import servimotos.almacen.persistencia.RepositorioRepuestos;
import servimotos.almacen.servicios.ServicioAlmacen;
import servimotos.clientes.controlador.ControladorClientes;
import servimotos.clientes.persistencia.RepositorioClientes;
import servimotos.clientes.servicios.ServicioClientes;
import servimotos.clientes.vista.VistaClientes;
import servimotos.datosArranque.DatosArranque;
import servimotos.facturacion.servicios.ServicioFacturacion;
import servimotos.ordenes.controlador.ControladorOrdenes;
import servimotos.ordenes.persistencia.RepositorioBahias;
import servimotos.ordenes.persistencia.RepositorioOrdenes;
import servimotos.ordenes.servicios.ServicioOrdenes;
import servimotos.ordenes.vista.VistaOrdenes;
import servimotos.Reportes.ControladorReportes;
import servimotos.Reportes.ServicioReportes;
import servimotos.Reportes.VistaReportes;

public class Servimotos {

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);

        RepositorioEmpleado repositorioEmpleado = new RepositorioEmpleado();
        RepositorioClientes repositorioClientes = new RepositorioClientes();
        RepositorioRepuestos repositorioRepuestos = new RepositorioRepuestos();
        RepositorioOrdenes repositorioOrdenes = new RepositorioOrdenes();
        RepositorioBahias repositorioBahias = new RepositorioBahias();

        DatosArranque datosArranque = new DatosArranque(repositorioEmpleado, repositorioClientes,
                repositorioRepuestos, repositorioOrdenes, repositorioBahias);
        datosArranque.cargarDatosDeArranque();

        ServicioAdministracion servicioAdministracion = new ServicioAdministracion(repositorioEmpleado);
        ControladorSesion controladorSesion = new ControladorSesion(servicioAdministracion);
        VistaSesion vistaSesion = new VistaSesion(controladorSesion, teclado);

        ServicioClientes servicioClientes = new ServicioClientes(repositorioClientes);
        ControladorClientes controladorClientes = new ControladorClientes(servicioClientes);
        VistaClientes vistaClientes = new VistaClientes(controladorClientes, teclado);

        ServicioAlmacen servicioAlmacen = new ServicioAlmacen(repositorioRepuestos);
        ServicioFacturacion servicioFacturacion = new ServicioFacturacion();
        ServicioOrdenes servicioOrdenes = new ServicioOrdenes(repositorioOrdenes, servicioAlmacen,
                servicioFacturacion, servicioClientes, servicioAdministracion, repositorioBahias);
        ControladorOrdenes controladorOrdenes = new ControladorOrdenes(servicioOrdenes);
        VistaOrdenes vistaOrdenes = new VistaOrdenes(controladorOrdenes, vistaClientes, teclado);

        ServicioReportes servicioReportes = new ServicioReportes(servicioClientes, servicioOrdenes);
        ControladorReportes controladorReportes = new ControladorReportes(servicioReportes);
        VistaReportes vistaReportes = new VistaReportes(controladorReportes, teclado);

        VistaPrincipal vistaPrincipal = new VistaPrincipal(teclado, vistaSesion, vistaClientes, vistaOrdenes, vistaReportes);
        vistaPrincipal.iniciar();
    }
}
