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
import servimotos.ordenDeTrabajo.controlador.ControladorOrdenes;
import servimotos.ordenDeTrabajo.persistencia.RepositorioOrdenes;
import servimotos.ordenDeTrabajo.servicios.ServicioOrdenes;
import servimotos.ordenDeTrabajo.vista.VistaOrdenes;

public class Servimotos {

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);

        RepositorioEmpleado repositorioEmpleado = new RepositorioEmpleado();
        RepositorioClientes repositorioClientes = new RepositorioClientes();
        RepositorioRepuestos repositorioRepuestos = new RepositorioRepuestos();
        RepositorioOrdenes repositorioOrdenes = new RepositorioOrdenes();

        DatosArranque datosArranque = new DatosArranque(repositorioEmpleado, repositorioClientes,
                repositorioRepuestos, repositorioOrdenes);
        datosArranque.cargarDatosDeArranque();

        ServicioAdministracion servicioAdministracion = new ServicioAdministracion(repositorioEmpleado);
        ControladorSesion controladorSesion = new ControladorSesion(servicioAdministracion);
        VistaSesion vistaSesion = new VistaSesion(controladorSesion, teclado);

        ServicioClientes servicioClientes = new ServicioClientes(repositorioClientes);
        ControladorClientes controladorClientes = new ControladorClientes(servicioClientes);
        VistaClientes vistaClientes = new VistaClientes(controladorClientes, teclado);

        // El almacen no tiene vista ni controlador: solo se usa a traves de
        // su servicio, y quien lo usa es el servicio de ordenes.
        ServicioAlmacen servicioAlmacen = new ServicioAlmacen(repositorioRepuestos);

        ServicioOrdenes servicioOrdenes = new ServicioOrdenes(repositorioOrdenes, servicioAlmacen);
        ControladorOrdenes controladorOrdenes = new ControladorOrdenes(servicioOrdenes);
        VistaOrdenes vistaOrdenes = new VistaOrdenes(controladorOrdenes, teclado);

        VistaPrincipal vistaPrincipal = new VistaPrincipal(teclado, vistaSesion, vistaClientes, vistaOrdenes);
        vistaPrincipal.iniciar();
    }
}
