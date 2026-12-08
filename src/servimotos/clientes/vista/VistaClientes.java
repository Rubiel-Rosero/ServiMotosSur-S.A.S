package servimotos.clientes.vista;
import servimotos.clientes.controlador.ControladorClientes;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.ClienteYaRegistradoException;
import servimotos.clientes.modelo.Motocicleta;
import servimotos.clientes.modelo.PlacaYaRegistradaException;
import servimotos.clientes.modelo.TipoCliente;
import servimotos.clientes.modelo.Autorizacion;
import servimotos.clientes.modelo.ClienteNoRegistradoException;
import servimotos.clientes.modelo.MedioAutorizacion;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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
        Cliente c = buscarClienteOMoto();
        if(c == null){
            return;
        }
        String documento = c.getDocumento();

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

        public void buscarClienteOMotocicleta() {
        System.out.println();
        System.out.println("-------------- Buscar cliente o motocicleta --------------");

        Cliente c = buscarClienteOMoto();
        if (c != null) {
            mostrarCliente(c);
        }
    }
         public void gestionarAutorizacion() {
        System.out.println("\n--------- Autorizacion datos ---------");
        System.out.print("Documento: ");
        String documento = teclado.nextLine().trim();

        try {
            Cliente c = controladorClientes.buscarCliente(documento);
            if (c.tieneAutorizacionVigente(LocalDate.now())) {
                System.out.println("Ya tiene autorizacion vigente: " + c.getAutorizacion());
                return;
            }
            System.out.println("No tiene autorizacion vigente. Se va a registrar una nueva.");
            MedioAutorizacion medio = leerMedio();
            System.out.print("Finalidades aceptadas (separadas por coma): ");
            List<String> finalidades = leerFinalidades();
            if (finalidades.isEmpty()) {
                System.out.println("Debe indicar al menos una finalidad.");
                return;
            }
            Autorizacion a = controladorClientes.registrarAutorizacion(documento, medio, finalidades);
            System.out.println("Autorizacion registrada: " + a);
        } catch (ClienteNoRegistradoException ex) {
            System.out.println("Ese cliente no esta registrado.");
        }
    }

    private List<String> leerFinalidades() {
        String entrada = teclado.nextLine().trim();
        List<String> finalidades = new ArrayList<>();
        if (entrada.isEmpty()) {
            return finalidades;
        }
        for (String parte : entrada.split(",")) {
            String limpia = parte.trim();
            if (!limpia.isEmpty()) {
                finalidades.add(limpia);
            }
        }
        return finalidades;
    }

    private MedioAutorizacion leerMedio() {
        System.out.println("Medio (1 presencial, 2 telefonica, 3 correo, 4 formulario web): ");
        while (true) {
            String op = teclado.nextLine().trim();
            if (op.equals("1")) return MedioAutorizacion.PRESENCIAL;
            if (op.equals("2")) return MedioAutorizacion.TELEFONICA;
            if (op.equals("3")) return MedioAutorizacion.CORREO;
            if (op.equals("4")) return MedioAutorizacion.FORMULARIO_WEB;
            System.out.print("Escoja 1 a 4: ");
        }
    }
    private void mostrarCliente(Cliente c){
        System.out.println();
        System.out.println("Cliente: " + c.getNombre() + " (" + c.getDocumento() + ")");
        System.out.println(" Telefono: " + c.getTelefono());
        System.out.println(" Direccion: " + c.getDireccion());
        System.out.println(" Tipo: " + c.getTipo());

        if(c.esFlota()){
            System.out.println(" Contacto: " + c.getContactoFlota());
            System.out.println(" Plazo de pago: " + c.getPlazoDePagoDias() + " dias");
        }
        System.out.println(" Cliente desde: " + c.getClienteDesde());

        if(c.getMotocicletas().isEmpty()){
            System.out.println(" Sin motocicletas registradas.");
        }else{
            System.out.println(" Motocicletas: ");
            for(Motocicleta m : c.getMotocicletas()){
                System.out.println(" " + m);
            }
        }
    }
    public Cliente buscarClienteOMoto(){
        System.out.println("Documento, placa o comienzo de la placa: ");
        String criterio = teclado.nextLine().trim();
        List<Cliente> coincidencias = controladorClientes.buscar(criterio);

        if(coincidencias.isEmpty()){
            System.out.println("No se encontro nada con ese criterio.");
            return null;
        }
        
        //si solo hay uno, no se hace escoger al asesor
        if(coincidencias.size() == 1){
            return coincidencias.get(0);
        }

        System.err.println("Hay " + coincidencias.size() + " coincidencias:");
        for(int i = 0; i < coincidencias.size(); i++){
            System.out.println(" " + (i + 1) + ") " + coincidencias.get(i));
        }
        return escoger(coincidencias);
    }

    private Cliente escoger(List<Cliente> coincidencias){
        while(true){
            System.out.print("Cual: ");
            int opcion = leerEntero();
            if(opcion >= 1 && opcion <= coincidencias.size()){
                return coincidencias.get(opcion - 1);
            }
            System.out.println("Escoja un numero de la lista.");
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
