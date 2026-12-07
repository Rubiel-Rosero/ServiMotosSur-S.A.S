package servimotos.Reportes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import servimotos.ordenes.modelo.OrdenDeTrabajo;

public class ControladorReportes {
    private ServicioReportes servicioReportes;

    public ControladorReportes(ServicioReportes servicioReportes) {
        this.servicioReportes = servicioReportes;
    }

    public Map<String, List<OrdenDeTrabajo>> generarReporte(String documentoFlota, LocalDate desde, LocalDate hasta) {
        return servicioReportes.generarReporte(documentoFlota, desde, hasta);
    }
}