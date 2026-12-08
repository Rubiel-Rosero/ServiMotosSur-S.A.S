package servimotos;

import java.util.NoSuchElementException;
import java.util.Scanner;

import servimotos.administracion.modelo.Empleado;
import servimotos.administracion.vista.VistaSesion;
import servimotos.clientes.vista.VistaClientes;
import servimotos.ordenes.vista.VistaOrdenes;
import servimotos.Reportes.VistaReportes;

public class VistaPrincipal {

    private Scanner teclado;
    private VistaSesion vistaSesion;
    private VistaClientes vistaClientes;
    private VistaOrdenes vistaOrdenes;
    private VistaReportes vistaReportes;

    public VistaPrincipal(Scanner teclado, VistaSesion vistaSesion, VistaClientes vistaClientes,
            VistaOrdenes vistaOrdenes, VistaReportes vistaReportes) {

        this.vistaReportes = vistaReportes;

        this.teclado = teclado;
        this.vistaSesion = vistaSesion;
        this.vistaClientes = vistaClientes;
        this.vistaOrdenes = vistaOrdenes;
    }

    public void iniciar() {

        System.out.println("==============================================");
        System.out.println("  SERVIMOTOS DEL SUR S.A.S. · MVP (consola)");
        System.out.println("==============================================");

        try {

            while (true) {

                System.out.println();
                System.out.println("1. Iniciar sesión");
                System.out.println("0. Salir");
                System.out.print("Opción: ");

                String opcion = teclado.nextLine().trim();

                if (opcion.equals("0")) {
                    break;
                }

                if (opcion.equals("1")) {
                    Empleado empleado = vistaSesion.IniciarSesion();
                    if (empleado != null) {
                        mostrarMenu(empleado);
                    }
                }
            }

        } catch (NoSuchElementException fin) {
            System.out.println();
            System.out.println("(Fin de la entrada)");
        }

        System.out.println("Hasta pronto.");
    }

    private void mostrarMenu(Empleado empleado) {

        while (true) {

            System.out.println();
            System.out.println("--------- Menú ---------");
            System.out.println("1. Registrar cliente");
            System.out.println("2. Registrar motocicleta");
            System.out.println("3. Buscar cliente o motocicleta");
            System.out.println("4. Abrir orden de trabajo");
            System.out.println("5. Elaborar cotización");
            System.out.println("6. Registrar respuesta del cliente a la cotización");
            System.out.println("7. Registrar autorización de datos");
            System.out.println("8. Generar reporte por flota");
            System.out.println("9. Asignar orden a mecánico y bahía");
            System.out.println("10. Registrar avance y cierre del trabajo");
            System.out.println("0. Cerrar sesión");
            System.out.print("Opción: ");

            String opcion = teclado.nextLine().trim();

            if (opcion.equals("0")) {
                return;
            }

            if (opcion.equals("1")) {
                vistaClientes.registrarCliente();
            }

            if (opcion.equals("2")) {
                vistaClientes.registrarMotocicleta();
            }

            if (opcion.equals("3")) {
                vistaClientes.buscarClienteOMotocicleta();
            }

            if (opcion.equals("4")) {
                vistaOrdenes.abrirOrden(empleado);
            }

            if(opcion.equals("5")){
                vistaOrdenes.elaborarCotizacion();
            }

            if (opcion.equals("6")) {
                vistaOrdenes.registrarRespuestaDelCliente();
            }

            if (opcion.equals("7")) {
                vistaClientes.gestionarAutorizacion();
            }

            if (opcion.equals("8")) {
                vistaReportes.mostrarReporte();
            }

            if (opcion.equals("9")) {
                vistaOrdenes.asignarOrdenAMecanicoYBahia(empleado);
            }

            if (opcion.equals("10")) {
                vistaOrdenes.registrarAvanceYCierre(empleado);
            }
        }
    }
}
