package servimotos;

import java.util.Scanner;

import servimotos.administracion.controlador.ControladorSesion;
import servimotos.administracion.persistencia.RepositorioEmpleado;
import servimotos.administracion.servicios.ServicioAdministracion;
import servimotos.administracion.vista.VistaSesion;
import servimotos.datosArranque.DatosArranque;
public class Servimotos {
    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        RepositorioEmpleado repositorioEmpleado = new RepositorioEmpleado();
        DatosArranque datosArranque = new DatosArranque(repositorioEmpleado);
        datosArranque.cargarDatosDeArranque();
        ServicioAdministracion servicioAdministracion = new ServicioAdministracion(repositorioEmpleado);
        ControladorSesion controladorSesion = new ControladorSesion(servicioAdministracion);
        VistaSesion vistaSesion = new VistaSesion(controladorSesion, teclado);
        VistaPrincipal vistaPrincipal = new VistaPrincipal(teclado, vistaSesion);
        vistaPrincipal.iniciar();
    }
}
