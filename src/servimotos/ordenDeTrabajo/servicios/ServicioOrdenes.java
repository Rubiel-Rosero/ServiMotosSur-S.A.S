package servimotos.ordenDeTrabajo.servicios;

import java.time.LocalDateTime;
import java.util.List;
import servimotos.almacen.modelo.ExistenciaInsuficienteException;
import servimotos.almacen.servicios.ServicioAlmacen;
import servimotos.ordenDeTrabajo.modelo.Cotizacion;
import servimotos.ordenDeTrabajo.modelo.LineaDeRepuesto;
import servimotos.ordenDeTrabajo.modelo.OrdenDeTrabajo;
import servimotos.ordenDeTrabajo.persistencia.RepositorioOrdenes;

// Coordina el caso: busca la orden, le pide el cambio, manda a apartar al
// almacen y guarda. No revisa ninguna regla del negocio: eso lo hacen la
// orden y la cotizacion.
public class ServicioOrdenes {

    private RepositorioOrdenes repositorioOrdenes;
    private ServicioAlmacen servicioAlmacen;

    public ServicioOrdenes(RepositorioOrdenes repositorioOrdenes,
            ServicioAlmacen servicioAlmacen) {
        this.repositorioOrdenes = repositorioOrdenes;
        this.servicioAlmacen = servicioAlmacen;
    }

    // Consulta: no cambia nada. La orden entrega su cotizacion porque la contiene.
    public Cotizacion consultarCotizacion(int numero) {
        return buscarOrden(numero).getCotizacionVigente();
    }

    public OrdenDeTrabajo registrarAprobacion(int numero, List<Integer> numerosDeLinea,
            String medio) {
        OrdenDeTrabajo orden = buscarOrden(numero);
        orden.registrarAprobacion(numerosDeLinea, medio, LocalDateTime.now());
        for (LineaDeRepuesto linea : orden.repuestosPorApartar()) {
            try {
                servicioAlmacen.apartar(linea.getRepuesto().getCodigo(), linea.getCantidad());
            } catch (ExistenciaInsuficienteException e) {
                // No alcanzo: la linea queda pendiente por pedir y la
                // aprobacion sigue adelante.
                linea.marcarPendientePorPedir();
            }
        }
        repositorioOrdenes.guardar(orden);
        return orden;
    }

    public OrdenDeTrabajo registrarRechazo(int numero, String medio) {
        OrdenDeTrabajo orden = buscarOrden(numero);
        orden.registrarRechazo(medio, LocalDateTime.now());
        repositorioOrdenes.guardar(orden);
        return orden;
    }

    private OrdenDeTrabajo buscarOrden(int numero) {
        OrdenDeTrabajo orden = repositorioOrdenes.buscar(numero);
        if (orden == null) {
            throw new IllegalArgumentException("No existe la orden numero " + numero);
        }
        return orden;
    }
}
