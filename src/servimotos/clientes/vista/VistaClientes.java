package servimotos.clientes.vista;
import servimotos.clientes.controlador.ControladorClientes;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.ClienteYaRegistradoException;
import servimotos.clientes.modelo.Motocicleta;
import servimotos.clientes.modelo.PlacaYaRegistradaException;
import servimotos.clientes.modelo.TipoCliente;
import java.util.Scanner;
// Lo que el asesor ve y escribe en pantalla.
public class VistaClientes {
    private ControladorClientes controladorClientes;
    private Scanner teclado;

    public VistaClientes(ControladorClientes controladorClientes, Scanner teclado) {
        this.controladorClientes = controladorClientes;
        this.teclado = teclado;
    }

    // Primero el documento. Si ya existe, se avisa y no se pide nada mas.
    public void registrarCliente() {
        System.out.println();
        System.out.println("--------- Registrar cliente ---------");

        System.out.print("Documento: ");
        String documento = teclado.nextLine().trim();

        try {
            controladorClientes.verificarNuevoCliente(documento);
        } catch (ClienteYaRegistradoException ex) {
            System.out.println("Ese documento ya esta registrado.");
            System.out.println("Cliente: " + ex.getExistente());
            return;
        }

        System.out.print("Nombre: ");
        String nombre = teclado.nextLine().trim();

        System.out.print("Telefono: ");
        String telefono = teclado.nextLine().trim();

        System.out.print("Direccion: ");
        String direccion = teclado.nextLine().trim();

        TipoCliente tipo = leerTipo();

        String contactoFlota = null;
        Integer plazoDePagoDias = null;

        if (tipo == TipoCliente.FLOTA) {
            System.out.print("Persona de contacto: ");
            contactoFlota = teclado.nextLine().trim();

            System.out.print("Plazo de pago en dias (30 o 45): ");
            plazoDePagoDias = leerEntero();
        }

        Cliente c = controladorClientes.registrarCliente(documento, nombre, telefono, direccion, tipo, contactoFlota, plazoDePagoDias);

        System.out.println("Cliente registrado: " + c);
    }

    // El cliente ya debe estar registrado: la moto se guarda a su nombre.
    public void registrarMotocicleta() {
        System.out.println();
        System.out.println("--------- Registrar motocicleta ---------");

        System.out.print("Documento del cliente: ");
        String documento = teclado.nextLine().trim();

        Cliente c = controladorClientes.buscarCliente(documento);
        if (c == null) {
            System.out.println("No hay ningun cliente con ese documento.");
            return;
        }

        System.out.println("Cliente: " + c);

        System.out.print("Placa: ");
        String placa = teclado.nextLine().trim();

        System.out.print("Marca: ");
        String marca = teclado.nextLine().trim();

        System.out.print("Linea: ");
        String linea = teclado.nextLine().trim();

        System.out.print("Cilindraje: ");
        int cilindraje = leerEntero();

        System.out.print("Color: ");
        String color = teclado.nextLine().trim();

        System.out.print("Numero de motor: ");
        String motor = teclado.nextLine().trim();

        System.out.print("Numero de chasis: ");
        String chasis = teclado.nextLine().trim();

        try {
            Motocicleta m = controladorClientes.registrarMotocicleta(documento, placa, marca, linea, cilindraje, color, motor, chasis);
            System.out.println("Motocicleta registrada: " + m);
        } catch (PlacaYaRegistradaException ex) {
            System.out.println("Esa placa ya esta registrada.");
            System.out.println("Propietario actual: " + ex.getPropietario());
        }
    }

    private TipoCliente leerTipo() {
        while (true) {
            System.out.print("Tipo (1 particular, 2 flota): ");
            String opcion = teclado.nextLine().trim();
            if (opcion.equals("1")) {
                return TipoCliente.PARTICULAR;
            }
            if (opcion.equals("2")) {
                return TipoCliente.FLOTA;
            }
            System.out.println("Escoja 1 o 2.");
        }
    }

    private int leerEntero() {
        while (true) {
            String entrada = teclado.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException ex) {
                System.out.print("Escriba un numero: ");
            }
        }
    }
}
