package servimotos;

import java.util.NoSuchElementException;
import java.util.Scanner;

import servimotos.administracion.modelo.Empleado;
import servimotos.administracion.vista.VistaSesion;
import servimotos.clientes.vista.VistaClientes;

public class VistaPrincipal {

    private Scanner teclado;
    private VistaSesion vistaSesion;
    private VistaClientes vistaClientes;

    public VistaPrincipal(Scanner teclado, VistaSesion vistaSesion, VistaClientes vistaClientes) {
        this.teclado = teclado;
        this.vistaSesion = vistaSesion;
        this.vistaClientes = vistaClientes;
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
        }
    }
}
