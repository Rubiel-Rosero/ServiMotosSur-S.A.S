package servimotos.ordenes.modelo;

import servimotos.almacen.modelo.Servicio;

// Una linea de mano de obra dentro de la cotizacion.
public class LineaDeServicio extends LineaDeCotizacion {

    private Servicio servicio;
    private boolean terminado;

    public LineaDeServicio(Servicio servicio, int cantidad, double precioUnitario) {
        super(cantidad, precioUnitario);
        this.servicio = servicio;
        this.terminado = false;
    }

    public Servicio getServicio() { return servicio; }
    public boolean estaTerminado() { return terminado; }

    @Override
    public String getDescripcion() {
        return servicio.getNombre();
    }

    // Agregado para CU-16: marca el servicio como terminado por el mecanico.
    public void marcarTerminada() {
        this.terminado = true;
    }
}
