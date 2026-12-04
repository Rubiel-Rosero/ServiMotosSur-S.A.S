package servimotos.almacen.modelo;

// Un servicio de la lista de precios del taller (mano de obra).
public class Servicio {

    private String codigo;
    private String nombre;
    private double tarifa;

    public Servicio(String codigo, String nombre, double tarifa) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.tarifa = tarifa;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public double getTarifa() { return tarifa; }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
