package servimotos.almacen.modelo;

// Una referencia del almacen. Sabe cuanto tiene en bodega y cuanto ya esta
// apartado para ordenes aprobadas.
public class Repuesto {

    private String codigo;
    private String nombre;
    private double precioVenta;
    private int existencia;
    private int cantidadApartada;

    public Repuesto(String codigo, String nombre, double precioVenta, int existencia) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioVenta = precioVenta;
        this.existencia = existencia;
        this.cantidadApartada = 0;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public double getPrecioVenta() { return precioVenta; }
    public int getExistencia() { return existencia; }
    public int getCantidadApartada() { return cantidadApartada; }

    // Lo que de verdad se puede comprometer: lo que hay menos lo ya apartado.
    public int getDisponible() {
        return existencia - cantidadApartada;
    }

    // Aparta unidades para una orden. Si no alcanza no aparta nada y avisa.
    public void apartar(int cantidad) {
        if (cantidad > getDisponible()) {
            throw new ExistenciaInsuficienteException(codigo, cantidad, getDisponible());
        }
        cantidadApartada += cantidad;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (disponible " + getDisponible() + ")";
    }
}
