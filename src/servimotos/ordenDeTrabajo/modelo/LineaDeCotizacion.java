package servimotos.ordenDeTrabajo.modelo;

// Lo comun a toda linea de una cotizacion: cuanto, a que precio y si el
// cliente la aprobo. No se instancia sola: se usa LineaDeServicio o
// LineaDeRepuesto.
public abstract class LineaDeCotizacion {

    private int cantidad;
    private double precioUnitario;
    private boolean aprobado;

    protected LineaDeCotizacion(int cantidad, double precioUnitario) {
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.aprobado = false;
    }

    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public boolean estaAprobado() { return aprobado; }

    public double getSubtotal() {
        return cantidad * precioUnitario;
    }

    public void aprobar() { this.aprobado = true; }
    public void rechazar() { this.aprobado = false; }

    // Cada hija dice que es lo que esta cobrando.
    public abstract String getDescripcion();

    @Override
    public String toString() {
        return cantidad + " x " + getDescripcion() + "  $" + getSubtotal();
    }
}
