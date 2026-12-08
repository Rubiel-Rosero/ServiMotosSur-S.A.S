package servimotos.ordenes.controlador;

import java.util.List;
import servimotos.administracion.modelo.Sede;
import servimotos.almacen.modelo.Repuesto;
import servimotos.ordenes.modelo.Bahia;
import servimotos.ordenes.modelo.Cotizacion;
import servimotos.ordenes.modelo.LineaDeCotizacion;
import servimotos.ordenes.modelo.NivelCombustible;
import servimotos.ordenes.modelo.OrdenDeTrabajo;
import servimotos.ordenes.servicios.ServicioOrdenes;

// Puente entre lo que el asesor escribe y las reglas del negocio.
public class ControladorOrdenes {

    private ServicioOrdenes servicioOrdenes;

    public ControladorOrdenes(ServicioOrdenes servicioOrdenes) {
        this.servicioOrdenes = servicioOrdenes;
    }

    public Cotizacion elaborarCotizacion(int numero, List<LineaDeCotizacion> lineas) {
        return servicioOrdenes.elaborarCotizacion(numero, lineas);
    }

    public Repuesto consultarRepuesto(String codigo) {
        return servicioOrdenes.consultarRepuesto(codigo);
    }

    public List<Repuesto> listarRepuestos() {
        return servicioOrdenes.listarRepuestos();
    }

    public Cotizacion consultarCotizacion(int numero) {
        return servicioOrdenes.consultarCotizacion(numero);
    }

    public OrdenDeTrabajo registrarAprobacion(int numero, List<Integer> numerosDeLinea, String medio) {
        return servicioOrdenes.registrarAprobacion(numero, numerosDeLinea, medio);
    }

    public OrdenDeTrabajo registrarRechazo(int numero, String medio) {
        return servicioOrdenes.registrarRechazo(numero, medio);
    }

    public OrdenDeTrabajo abrirOrden(String placa, String motivo, int kilometraje, NivelCombustible nivelCombustible, String accesorios, boolean clienteEspera, String posicionPasillo){
        return servicioOrdenes.abrirOrden(placa, motivo, kilometraje, nivelCombustible, accesorios, clienteEspera, posicionPasillo);
    }

    // CU-11 y CU-16
    public List<OrdenDeTrabajo> consultarCola(Sede sede) {
        return servicioOrdenes.consultarCola(sede);
    }

    public List<Bahia> listarBahias(Sede sede) {
        return servicioOrdenes.listarBahias(sede);
    }

    public OrdenDeTrabajo asignar(int numero, String documentoMecanico, int numeroBahia,
            String documentoSupervisor) {
        return servicioOrdenes.asignar(numero, documentoMecanico, numeroBahia, documentoSupervisor);
    }

    public List<OrdenDeTrabajo> listarAsignadas(String documentoMecanico) {
        return servicioOrdenes.listarAsignadas(documentoMecanico);
    }

    public OrdenDeTrabajo registrarAvance(int numero, List<Integer> numerosDeLinea) {
        return servicioOrdenes.registrarAvance(numero, numerosDeLinea);
    }
}
