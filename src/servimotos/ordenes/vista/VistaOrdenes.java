package servimotos.ordenes.vista;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import servimotos.administracion.modelo.Empleado;
import servimotos.administracion.modelo.Rol;
import servimotos.administracion.modelo.Sede;
import servimotos.almacen.modelo.Repuesto;
import servimotos.almacen.modelo.Servicio;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.Motocicleta;
import servimotos.clientes.vista.VistaClientes;
import servimotos.ordenes.controlador.ControladorOrdenes;
import servimotos.ordenes.modelo.AprobacionNoPermitidaException;
import servimotos.ordenes.modelo.AsignacionNoPermitidaException;
import servimotos.ordenes.modelo.AutorizacionNoVigenteExcepcion;
import servimotos.ordenes.modelo.Bahia;
import servimotos.ordenes.modelo.Cotizacion;
import servimotos.ordenes.modelo.LineaDeCotizacion;
import servimotos.ordenes.modelo.LineaDeRepuesto;
import servimotos.ordenes.modelo.LineaDeServicio;
import servimotos.ordenes.modelo.NivelCombustible;
import servimotos.ordenes.modelo.OrdenDeTrabajo;
import servimotos.ordenes.modelo.RecepcionInvalidaExcepcion;
import servimotos.ordenes.modelo.TrabajoSinAprobarException;
import servimotos.ordenes.modelo.TransicionNoPermitidaException;

// Lo que el asesor ve y escribe cuando el cliente responde la cotizacion.
public class VistaOrdenes {

    private ControladorOrdenes controladorOrdenes;
    private Scanner teclado;
    private VistaClientes vistaClientes;

    public VistaOrdenes(ControladorOrdenes controladorOrdenes, VistaClientes vistaClientes, Scanner teclado) {
        this.controladorOrdenes = controladorOrdenes;
        this.vistaClientes = vistaClientes;
        this.teclado = teclado;
    }

    // CU-13 Elaborar cotizacion: solicita numero de orden, servicios y repuestos,
    // llama a elaborarCotizacion(numero, lineas) y muestra la cotizacion con su vencimiento.
    public void elaborarCotizacion() {
        System.out.println();
        System.out.println("--------- Elaborar cotizacion ---------");

        System.out.print("Numero de la orden: ");
        int numero = leerEntero();

        List<LineaDeCotizacion> lineas = leerLineasDeCotizacion();
        if (lineas == null) {
            System.out.println("Elaboracion de cotizacion cancelada.");
            return;
        }

        try {
            Cotizacion cotizacion = controladorOrdenes.elaborarCotizacion(numero, lineas);
            System.out.println();
            System.out.println("Cotizacion elaborada.");
            mostrarCotizacion(cotizacion);
            mostrarPendientesPorPedir(cotizacion);
        } catch (IllegalArgumentException | TransicionNoPermitidaException ex) {
            System.out.println();
            System.out.println("No se pudo elaborar la cotizacion: " + ex.getMessage());
        }
    }

    private List<LineaDeCotizacion> leerLineasDeCotizacion() {
        List<LineaDeCotizacion> lineas = new ArrayList<>();
        while (true) {
            System.out.println();
            System.out.println("1. Agregar servicio");
            System.out.println("2. Agregar repuesto");
            System.out.println("3. Finalizar cotizacion");
            System.out.println("0. Cancelar");
            System.out.print("Opcion: ");
            String opcion = teclado.nextLine().trim();

            if (opcion.equals("0")) {
                return null;
            }
            if (opcion.equals("1")) {
                LineaDeServicio ls = leerLineaDeServicio();
                lineas.add(ls);
                System.out.println("Servicio agregado: " + ls);
            } else if (opcion.equals("2")) {
                LineaDeRepuesto lr = leerLineaDeRepuesto();
                if (lr != null) {
                    lineas.add(lr);
                    System.out.println("Repuesto agregado: " + lr);
                }
            } else if (opcion.equals("3")) {
                if (lineas.isEmpty()) {
                    System.out.println("Debe agregar al menos un servicio o repuesto.");
                } else {
                    return lineas;
                }
            } else {
                System.out.println("Escoja 1, 2, 3 o 0.");
            }
        }
    }

    private LineaDeServicio leerLineaDeServicio() {
        System.out.print("Codigo del servicio: ");
        String codigo = teclado.nextLine().trim();
        System.out.print("Nombre del servicio: ");
        String nombre = teclado.nextLine().trim();
        double tarifa = leerDoublePositivo("Tarifa del servicio: ");
        int cantidad = leerCantidadPositiva();
        return new LineaDeServicio(new Servicio(codigo, nombre, tarifa), cantidad, tarifa);
    }

    private LineaDeRepuesto leerLineaDeRepuesto() {
        List<Repuesto> repuestos = controladorOrdenes.listarRepuestos();
        if (repuestos.isEmpty()) {
            System.out.println("No hay repuestos registrados en el almacen.");
            return null;
        }
        System.out.println("Repuestos disponibles en almacen:");
        for (Repuesto r : repuestos) {
            System.out.println("  " + r + " ($" + r.getPrecioVenta() + ")");
        }
        System.out.print("Codigo del repuesto: ");
        String codigo = teclado.nextLine().trim();
        Repuesto repuesto = controladorOrdenes.consultarRepuesto(codigo);
        if (repuesto == null) {
            System.out.println("No existe el repuesto " + codigo);
            return null;
        }
        int cantidad = leerCantidadPositiva();
        boolean aportado = leerAportadoPorCliente();
        double precio = aportado ? 0 : repuesto.getPrecioVenta();
        return new LineaDeRepuesto(repuesto, cantidad, precio, aportado);
    }

    private int leerCantidadPositiva() {
        while (true) {
            System.out.print("Cantidad: ");
            int cantidad = leerEntero();
            if (cantidad > 0) {
                return cantidad;
            }
            System.out.println("La cantidad debe ser mayor que 0.");
        }
    }

    private double leerDoublePositivo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = teclado.nextLine().trim();
            try {
                double valor = Double.parseDouble(entrada);
                if (valor > 0) {
                    return valor;
                }
            } catch (NumberFormatException ex) {
                // Reintenta abajo.
            }
            System.out.println("Escriba un valor numerico mayor que 0.");
        }
    }

    private boolean leerAportadoPorCliente() {
        while (true) {
            System.out.print("¿El repuesto es aportado por el cliente? (1 No, 2 Si): ");
            String opcion = teclado.nextLine().trim();
            if (opcion.equals("1")) {
                return false;
            }
            if (opcion.equals("2")) {
                return true;
            }
            System.out.println("Escoja 1 o 2.");
        }
    }

    private void mostrarPendientesPorPedir(Cotizacion cotizacion) {
        for (LineaDeCotizacion linea : cotizacion.getLineas()) {
            if (linea instanceof LineaDeRepuesto) {
                LineaDeRepuesto lr = (LineaDeRepuesto) linea;
                if (lr.estaPendientePorPedir()) {
                    System.out.println("  " + lr.getRepuesto().getNombre()
                            + ": sin existencia en la sede, queda pendiente por pedir.");
                }
            }
        }
    }

    // Primero se muestra la cotizacion, y solo despues se pregunta la
    // respuesta del cliente: aprobar una parte o rechazar todo.
    public void registrarRespuestaDelCliente() {
        System.out.println();
        System.out.println("--------- Respuesta del cliente a la cotizacion ---------");

        System.out.print("Numero de la orden: ");
        int numero = leerEntero();

        Cotizacion cotizacion;
        try {
            cotizacion = controladorOrdenes.consultarCotizacion(numero);
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
            return;
        }

        if (cotizacion == null) {
            System.out.println("Esa orden todavia no tiene cotizacion.");
            return;
        }

        mostrarCotizacion(cotizacion);

        if (!preguntaSiAprueba()) {
            registrarRechazo(numero);
            return;
        }

        registrarAprobacion(numero);
    }

    // Paso 7 del diagrama 7A: lineas, total y vigencia. La vista puede
    // preguntarle a la cotizacion si esta vigente porque solo la esta
    // leyendo: no la crea ni la cambia.
    private void mostrarCotizacion(Cotizacion cotizacion) {
        System.out.println();
        List<LineaDeCotizacion> lineas = cotizacion.getLineas();
        for (int i = 0; i < lineas.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + lineas.get(i));
        }
        if (cotizacion.getDescuento() != null && cotizacion.getDescuento() > 0) {
            System.out.println("  Descuento flota: -$" + cotizacion.getDescuento());
        }
        System.out.println("  Total: $" + cotizacion.getTotal());
        System.out.println("  Emitida el " + cotizacion.getFechaEmision()
                + ", vence el " + cotizacion.getFechaVencimiento());
        if (cotizacion.estaVigente(LocalDate.now())) {
            System.out.println("  Estado: vigente");
        } else {
            System.out.println("  Estado: VENCIDA");
        }
    }

    // El cliente aprobo algo: se piden los numeros de las lineas y el medio.
    private void registrarAprobacion(int numero) {
        List<Integer> numerosDeLinea = leerNumerosDeLinea();
        String medio = leerMedio();

        try {
            OrdenDeTrabajo orden = controladorOrdenes.registrarAprobacion(numero, numerosDeLinea, medio);
            System.out.println();
            System.out.println("Aprobacion registrada. La orden quedo " + orden.getEstado() + ".");
            mostrarLoApartado(orden);
        } catch (AprobacionNoPermitidaException ex) {
            System.out.println();
            System.out.println("No se pudo aprobar: " + ex.getMessage());
        } catch (TransicionNoPermitidaException ex) {
            System.out.println();
            System.out.println(ex.getMessage());
        }
    }

    private void registrarRechazo(int numero) {
        String medio = leerMedio();

        try {
            OrdenDeTrabajo orden = controladorOrdenes.registrarRechazo(numero, medio);
            System.out.println();
            System.out.println("Rechazo registrado. La orden quedo " + orden.getEstado() + ".");
        } catch (TransicionNoPermitidaException ex) {
            System.out.println();
            System.out.println(ex.getMessage());
        }
    }

    // Lo que el almacen alcanzo a apartar y lo que quedo por pedir.
    private void mostrarLoApartado(OrdenDeTrabajo orden) {
        for (LineaDeCotizacion linea : orden.getCotizacionVigente().getLineas()) {
            if (linea instanceof LineaDeRepuesto) {
                LineaDeRepuesto lr = (LineaDeRepuesto) linea;
                if (!lr.estaAprobado()) {
                    continue;
                }
                if (lr.estaPendientePorPedir()) {
                    System.out.println("  " + lr.getRepuesto().getNombre()
                            + ": sin existencia, queda pendiente por pedir.");
                } else {
                    System.out.println("  " + lr.getRepuesto().getNombre()
                            + ": " + lr.getCantidad() + " unidad(es) apartadas.");
                }
            }
        }
    }

    private boolean preguntaSiAprueba() {
        while (true) {
            System.out.println();
            System.out.print("El cliente (1 aprueba todo o una parte, 2 rechaza): ");
            String opcion = teclado.nextLine().trim();
            if (opcion.equals("1")) {
                return true;
            }
            if (opcion.equals("2")) {
                return false;
            }
            System.out.println("Escoja 1 o 2.");
        }
    }

    // Si el asesor no escribe ningun numero, la lista va vacia: es la
    // cotizacion la que decide que eso no se puede aprobar.
    private List<Integer> leerNumerosDeLinea() {
        System.out.print("Numeros de las lineas aprobadas, separados por coma: ");
        String entrada = teclado.nextLine().trim();

        List<Integer> numeros = new ArrayList<>();
        if (entrada.isEmpty()) {
            return numeros;
        }
        for (String parte : entrada.split(",")) {
            try {
                numeros.add(Integer.parseInt(parte.trim()));
            } catch (NumberFormatException ex) {
                System.out.println("Se ignoro \"" + parte.trim() + "\": no es un numero.");
            }
        }
        return numeros;
    }

    private String leerMedio() {
        while (true) {
            System.out.print("Medio de la respuesta (1 presencial, 2 whatsApp, 3 escrito): ");
            String opcion = teclado.nextLine().trim();
            if (opcion.equals("1")) {
                return "presencial";
            }
            if (opcion.equals("2")) {
                return "whatsApp";
            }
            if (opcion.equals("3")) {
                return "escrito";
            }
            System.out.println("Escoja 1, 2 o 3.");
        }
    }
    //Cu-09 Abrir orden de trabajo
    public void abrirOrden(Empleado asesor){
        System.out.println();
        System.out.println("------------- Abrir orden de trabajo -----------");
        
        //mensaje 2
        Cliente cliente = vistaClientes.buscarClienteOMoto();
        if(cliente == null){
            return;
        }

        String placa = escogerPlaca(cliente);
        if(placa == null){
            System.out.println("Ese cliente no tiene motocicleta registradas");
            return;
        }

        System.out.println("Motivo de ingreso, en las palabras del cliente");
        String motivo = teclado.nextLine().trim();

        System.out.println("Kilometraje: ");
        int kilometraje = leerEntero();

        NivelCombustible nivel = leerNivelCombustible();

        System.out.println("Accesorios que entrega: ");
        String accesorios = teclado.nextLine().trim();

        boolean clienteEspera = leerSiNo("El cliente espera en el taller");

        //la posicion del pasillo solo preguntara donde hay pasillo
        String posicionPasillo = null;
        if(asesor.getSede().tienePasillo()){
            System.out.println("Posicion en el pasillo: ");
            posicionPasillo = teclado.nextLine().trim();
        }

        try{
            OrdenDeTrabajo orden = controladorOrdenes.abrirOrden(placa, motivo, kilometraje, nivel, accesorios, clienteEspera, posicionPasillo);
            System.out.println();
            System.out.println("Orden abierta. Copia para el cliente");
            mostrarOrden(orden);
        }catch (AutorizacionNoVigenteExcepcion ex){
            System.out.println();
            System.out.println("No se puede abrir la orden: " + ex.getCliente().getNombre() + " no tiene autorizacion de tratamiento de datos vigente");
            System.out.println("Registrala primero con la opcion de autorizacion");
        }catch (RecepcionInvalidaExcepcion ex){
            System.out.println();
            System.out.println("No se puede abrir la orden: " + ex.getMessage());
        }catch (IllegalArgumentException ex){
            System.out.println();
            System.out.println(ex.getMessage());
        }
    }

    private String escogerPlaca(Cliente cliente){
        List<Motocicleta> motos = cliente.getMotocicletas();
        if(motos.isEmpty()){
            return null;
        }
        if(motos.size() == 1){
            return motos.get(0).getPlaca();
        }
        System.out.println("Motocicletas del cliente");
        for(int i = 0; i < motos.size(); i++){
            System.out.println(" " + (i + 1) + ") " + motos.get(i));
        }
        while(true){
            System.out.println("Cual trae: ");
            int opcion = leerEntero();
            if(opcion >= 1 && opcion <= motos.size()){
                return motos.get(opcion - 1).getPlaca();
            }
            System.out.println("Escoja un numero de la lista");
        }
    }

    private NivelCombustible leerNivelCombustible(){
        while(true){
            System.out.println("Combustible (1 reserva, 2 un cuarto, 3 medio, 4 lleno): ");
            String opcion = teclado.nextLine().trim();
            if(opcion.equals("1")) return NivelCombustible.RESERVA;
            if(opcion.equals("2")) return NivelCombustible.CUARTO;
            if(opcion.equals("3")) return NivelCombustible.MEDIO;
            if(opcion.equals("4")) return NivelCombustible.LLENO;
            System.out.println("Escoja del 1 al 4");
        }
    }

    private boolean leerSiNo(String pregunta){
        while(true){
            System.out.println(pregunta + " (s/n): ");
            String r = teclado.nextLine().trim().toLowerCase();
            if(r.equals("s")) return true;
            if(r.equals("n")) return false;
            System.out.println("Escriba s o n");
        }
    }

    private void mostrarOrden(OrdenDeTrabajo orden){
        System.out.println(" Orden No." + orden.getNumero() + " - " + orden.getEstado());
        System.out.println(" Cliente: " + orden.getCliente().getNombre());
        System.out.println(" Moto: " + orden.getMotocicleta());
        System.out.println(" Motivo: " + orden.getMotivoIngreso());
        System.out.println(" Kilometraje: " + orden.getKilometraje());
        System.out.println(" Combustible:  " + orden.getNivelCombustible());
        System.out.println(" Accesorios:  " + orden.getAccesorios());
        System.out.println(" Sede:  " + orden.getSede());
        if(orden.getPosicionPasillo() != null){
            System.out.println(" Pasillo " + orden.getPosicionPasillo());
        }
    } 

    // CU-11: Asignar orden a mecanico y bahia.
    public void asignarOrdenAMecanicoYBahia(Empleado jefeTaller) {
        System.out.println();
        System.out.println("--------- Asignar orden a mecanico y bahia ---------");

        Sede sede = (jefeTaller != null) ? jefeTaller.getSede() : Sede.SUR;

        List<OrdenDeTrabajo> cola = controladorOrdenes.consultarCola(sede);
        if (cola.isEmpty()) {
            System.out.println("No hay ordenes pendientes por asignar en la sede " + sede + ".");
            return;
        }

        System.out.println("Ordenes pendientes en " + sede + ":");
        for (OrdenDeTrabajo o : cola) {
            System.out.println("  #" + o.getNumero() + " - " + o.getMotocicleta().getPlaca()
                    + " [" + o.getEstado() + "] (" + o.getMotivoIngreso() + ")"
                    + (o.esClienteEspera() ? " [CLIENTE ESPERA]" : ""));
        }

        List<Bahia> bahias = controladorOrdenes.listarBahias(sede);
        if (!bahias.isEmpty()) {
            System.out.println("Bahias en " + sede + ":");
            for (Bahia b : bahias) {
                System.out.println("  " + b);
            }
        }

        System.out.print("Numero de la orden: ");
        int numero = leerEntero();

        System.out.print("Documento del mecanico: ");
        String documentoMecanico = teclado.nextLine().trim();

        System.out.print("Numero de bahia: ");
        int numeroBahia = leerEntero();

        System.out.print("Documento del supervisor (deje vacio si no aplica): ");
        String documentoSupervisor = teclado.nextLine().trim();

        try {
            OrdenDeTrabajo orden = controladorOrdenes.asignar(
                    numero, documentoMecanico, numeroBahia, documentoSupervisor);
            System.out.println("Asignacion confirmada: " + orden
                    + " -> Mecanico: " + orden.getMecanicoAsignado().getNombre()
                    + ", Bahia: " + orden.getBahiaAsignada().getNumero());
        } catch (AsignacionNoPermitidaException | TransicionNoPermitidaException | IllegalArgumentException ex) {
            System.out.println("No se pudo asignar: " + ex.getMessage());
        }
    }

    // CU-16: Registrar avance y cierre del trabajo.
    public void registrarAvanceYCierre(Empleado empleado) {
        System.out.println();
        System.out.println("--------- Registrar avance y cierre del trabajo ---------");

        String documentoMecanico = obtenerDocumentoMecanico(empleado);
        List<OrdenDeTrabajo> asignadas = controladorOrdenes.listarAsignadas(documentoMecanico);
        if (asignadas.isEmpty()) {
            System.out.println("No tiene ordenes activas asignadas.");
            return;
        }

        System.out.println("Ordenes asignadas al mecanico (" + documentoMecanico + "):");
        for (OrdenDeTrabajo o : asignadas) {
            System.out.println("  #" + o.getNumero() + " - " + o.getMotocicleta().getPlaca()
                    + " | Estado: " + o.getEstado());
            if (o.getCotizacionVigente() != null) {
                List<LineaDeCotizacion> lineas = o.getCotizacionVigente().getLineas();
                for (int i = 0; i < lineas.size(); i++) {
                    LineaDeCotizacion l = lineas.get(i);
                    if (l instanceof LineaDeServicio) {
                        LineaDeServicio ls = (LineaDeServicio) l;
                        System.out.println("     Linea " + (i + 1) + ": " + ls.getDescripcion()
                                + " [aprobado=" + ls.estaAprobado()
                                + ", terminado=" + ls.estaTerminado() + "]");
                    }
                }
            }
        }

        System.out.print("Numero de la orden: ");
        int numero = leerEntero();
        if (!estaEnLista(asignadas, numero)) {
            System.out.println("La orden #" + numero + " no esta asignada al mecanico " + documentoMecanico + ".");
            return;
        }

        System.out.print("Numeros de las lineas de servicio terminadas, separados por coma: ");
        String entrada = teclado.nextLine().trim();
        List<Integer> numerosDeLinea = new ArrayList<>();
        if (!entrada.isEmpty()) {
            for (String parte : entrada.split(",")) {
                try {
                    numerosDeLinea.add(Integer.parseInt(parte.trim()));
                } catch (NumberFormatException ex) {
                    System.out.println("Se ignoro \"" + parte.trim() + "\": no es un numero.");
                }
            }
        }

        try {
            OrdenDeTrabajo orden = controladorOrdenes.registrarAvance(numero, numerosDeLinea);
            System.out.println("Cierre confirmado: la orden #" + orden.getNumero()
                    + " quedo " + orden.getEstado() + " y lista para prueba de ruta.");
        } catch (TrabajoSinAprobarException ex) {
            System.out.println("No se puede cerrar el trabajo: " + ex.getMessage());
        } catch (TransicionNoPermitidaException | IllegalArgumentException ex) {
            System.out.println("No se pudo registrar el avance: " + ex.getMessage());
        }
    }

    private String obtenerDocumentoMecanico(Empleado empleado) {
        if (empleado == null) {
            System.out.print("Documento del mecanico: ");
            return teclado.nextLine().trim();
        }
        boolean soloMecanico = empleado.getRoles().contains(Rol.MECANICO)
                && !empleado.getRoles().contains(Rol.ADMINISTRADOR)
                && !empleado.getRoles().contains(Rol.JEFE_DE_TALLER);
        if (soloMecanico) {
            return empleado.getDocumento();
        }
        System.out.print("Documento del mecanico (Enter para usar el suyo: " + empleado.getDocumento() + "): ");
        String entrada = teclado.nextLine().trim();
        return entrada.isEmpty() ? empleado.getDocumento() : entrada;
    }

    private boolean estaEnLista(List<OrdenDeTrabajo> ordenes, int numero) {
        for (OrdenDeTrabajo o : ordenes) {
            if (o.getNumero() == numero) {
                return true;
            }
        }
        return false;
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
