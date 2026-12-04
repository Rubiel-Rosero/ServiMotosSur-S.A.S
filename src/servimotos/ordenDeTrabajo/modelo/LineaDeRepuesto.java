package servimotos.ordenDeTrabajo.modelo;

import servimotos.almacen.modelo.Repuesto;

// Una linea de repuesto dentro de la cotizacion. Sabe a que referencia del
// almacen corresponde y si toco dejarla pendiente por pedir.
public class LineaDeRepuesto extends LineaDeCotizacion {

    private Repuesto repuesto;
    private boolean aportadoPorCliente;
    private DisponibilidadRepuesto estadoDisponibilidad;

    public LineaDeRepuesto(Repuesto repuesto, int cantidad, double precioUnitario,
            boolean aportadoPorCliente) {
        super(cantidad, precioUnitario);
        this.repuesto = repuesto;
        this.aportadoPorCliente = aportadoPorCliente;
        this.estadoDisponibilidad = DisponibilidadRepuesto.DISPONIBLE;
    }

    public Repuesto getRepuesto() { return repuesto; }
    public boolean esAportadoPorCliente() { return aportadoPorCliente; }
    public DisponibilidadRepuesto getEstadoDisponibilidad() { return estadoDisponibilidad; }

    public boolean estaPendientePorPedir() {
        return estadoDisponibilidad == DisponibilidadRepuesto.PENDIENTE_POR_PEDIR;
    }

    // Cuando el almacen no tuvo con que apartar, la linea queda marcada
    // para que luego se le haga el pedido al proveedor.
    public void marcarPendientePorPedir() {
        this.estadoDisponibilidad = DisponibilidadRepuesto.PENDIENTE_POR_PEDIR;
    }

    @Override
    public String getDescripcion() {
        return repuesto.getNombre();
    }
}
