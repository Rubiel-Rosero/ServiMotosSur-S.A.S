package servimotos.ordenDeTrabajo.vista;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import servimotos.ordenDeTrabajo.controlador.ControladorOrdenes;
import servimotos.ordenDeTrabajo.modelo.AprobacionNoPermitidaException;
import servimotos.ordenDeTrabajo.modelo.Cotizacion;
import servimotos.ordenDeTrabajo.modelo.LineaDeCotizacion;
import servimotos.ordenDeTrabajo.modelo.LineaDeRepuesto;
import servimotos.ordenDeTrabajo.modelo.OrdenDeTrabajo;
import servimotos.ordenDeTrabajo.modelo.TransicionNoPermitidaException;

// Lo que el asesor ve y escribe cuando el cliente responde la cotizacion.
public class VistaOrdenes {

    private ControladorOrdenes controladorOrdenes;
    private Scanner teclado;

    public VistaOrdenes(ControladorOrdenes controladorOrdenes, Scanner teclado) {
        this.controladorOrdenes = controladorOrdenes;
        this.teclado = teclado;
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
