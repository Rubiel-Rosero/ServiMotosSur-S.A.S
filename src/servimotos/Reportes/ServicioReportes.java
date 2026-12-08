package servimotos.Reportes;

import servimotos.clientes.servicios.ServicioClientes;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.Motocicleta;
import servimotos.ordenes.servicios.ServicioOrdenes;
import servimotos.ordenes.modelo.OrdenDeTrabajo;
import java.time.LocalDate;
import java.util.*;

// CU55: reporte de mantenimientos por placa. No tiene repositorio propio.
public class ServicioReportes {
    private ServicioClientes servicioClientes;
    private ServicioOrdenes servicioOrdenes;

    public ServicioReportes(ServicioClientes servicioClientes, ServicioOrdenes servicioOrdenes) {
        this.servicioClientes = servicioClientes;
        this.servicioOrdenes = servicioOrdenes;
    }

    /**
     * CU55 - Genera reporte agrupado por placa.
     * @return mapa placa -> lista de órdenes cerradas en el rango.
     */
   public Map<String, List<OrdenDeTrabajo>> generarReporte(String documentoFlota, LocalDate desde, LocalDate hasta) {
    Cliente c = servicioClientes.buscarCliente(documentoFlota);
   Map<String, List<OrdenDeTrabajo>> reporte = new LinkedHashMap<>();
    for (Motocicleta m : c.getMotocicletas()) {
        reporte.put(m.getPlaca(), servicioOrdenes.ordenesCerradas(m.getPlaca(), desde, hasta));
    }
    return reporte;

    }
}
