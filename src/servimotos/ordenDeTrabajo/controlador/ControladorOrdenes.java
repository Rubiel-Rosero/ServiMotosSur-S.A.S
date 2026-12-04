package servimotos.ordenDeTrabajo.controlador;

import java.util.List;
import servimotos.ordenDeTrabajo.modelo.Cotizacion;
import servimotos.ordenDeTrabajo.modelo.OrdenDeTrabajo;
import servimotos.ordenDeTrabajo.servicios.ServicioOrdenes;

// Puente entre lo que el asesor escribe y las reglas del negocio.
public class ControladorOrdenes {

    private ServicioOrdenes servicioOrdenes;

    public ControladorOrdenes(ServicioOrdenes servicioOrdenes) {
        this.servicioOrdenes = servicioOrdenes;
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
