package servimotos.ordenes.controlador;

import java.util.List;
import servimotos.almacen.modelo.Repuesto;
import servimotos.ordenes.modelo.Cotizacion;
import servimotos.ordenes.modelo.LineaDeCotizacion;
import servimotos.ordenes.modelo.OrdenDeTrabajo;
import servimotos.administracion.modelo.Sede;
import servimotos.ordenes.modelo.NivelCombustible;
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

    public OrdenDeTrabajo abrirOrden(String placa, String motivo, int kilometraje,
            NivelCombustible nivel, String accesorios, boolean clienteEspera,
            String posicionPasillo, Sede sede) {
        return servicioOrdenes.abrirOrden(placa, motivo, kilometraje, nivel, accesorios,
                clienteEspera, posicionPasillo, sede);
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
}
