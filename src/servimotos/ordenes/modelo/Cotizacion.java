package servimotos.ordenes.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// La cotizacion de una orden. Es la experta en su propia vigencia y en sus
// lineas: ella es la que decide si una aprobacion se puede registrar.
public class Cotizacion {

    // Una cotizacion vale 8 dias desde que se emite.
    private static final int DIAS_DE_VIGENCIA = 8;

    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;
    private EstadoCotizacion estado;
    private Double descuento;
    private List<LineaDeCotizacion> lineas;
    private LocalDateTime fechaHoraRespuesta;
    private String medioRespuesta;

    public Cotizacion(LocalDate fechaEmision) {
        this(fechaEmision, null);
    }

    public Cotizacion(LocalDate fechaEmision, Double descuento) {
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaEmision.plusDays(DIAS_DE_VIGENCIA);
        this.estado = EstadoCotizacion.VIGENTE;
        this.descuento = descuento;
        this.lineas = new ArrayList<>();
    }

    public LocalDate getFechaEmision() { return fechaEmision; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public EstadoCotizacion getEstado() { return estado; }
    public Double getDescuento() { return descuento; }
    public LocalDateTime getFechaHoraRespuesta() { return fechaHoraRespuesta; }
    public String getMedioRespuesta() { return medioRespuesta; }

    public List<LineaDeCotizacion> getLineas() { return lineas; }

    public void agregarLinea(LineaDeCotizacion linea) {
        lineas.add(linea);
    }

    public void aplicarDescuento(Double descuento) {
        if (descuento != null && descuento < 0) {
            throw new IllegalArgumentException("El descuento no puede ser negativo.");
        }
        this.descuento = descuento;
    }

    // Suma de los subtotales de todas las lineas antes de aplicar descuentos.
    public double getSubtotal() {
        double suma = 0;
        for (LineaDeCotizacion linea : lineas) {
            suma += linea.getSubtotal();
        }
        return suma;
    }

    // El total es la suma de los subtotales, menos el descuento si lo hay.
    public double getTotal() {
        double total = getSubtotal();
        if (descuento != null) {
            total -= descuento;
        }
        return Math.max(0, total);
    }

    // Esta vigente mientras no haya pasado la fecha de vencimiento.
    public boolean estaVigente(LocalDate hoy) {
        return !hoy.isAfter(fechaVencimiento);
    }

    // Las lineas se identifican por su posicion dentro de la cotizacion:
    // la primera es la 1, la segunda la 2, y asi.
    public void registrarAprobacion(List<Integer> numerosDeLinea, String medio,
            LocalDateTime ahora) {
        if (!estaVigente(ahora.toLocalDate())) {
            estado = EstadoCotizacion.VENCIDA;
            throw new AprobacionNoPermitidaException(
                    "La cotizacion se vencio el " + fechaVencimiento);
        }
        if (numerosDeLinea.isEmpty()) {
            throw new AprobacionNoPermitidaException(
                    "Para aprobar debe haber al menos una linea aprobada");
        }
        for (int i = 0; i < lineas.size(); i++) {
            if (numerosDeLinea.contains(i + 1)) {
                lineas.get(i).aprobar();
            } else {
                lineas.get(i).rechazar();
            }
        }
        fechaHoraRespuesta = ahora;
        medioRespuesta = medio;
        estado = EstadoCotizacion.APROBADA;
    }

    // En el rechazo no se aprueba ninguna linea.
    public void registrarRechazo(String medio, LocalDateTime ahora) {
        for (LineaDeCotizacion linea : lineas) {
            linea.rechazar();
        }
        fechaHoraRespuesta = ahora;
        medioRespuesta = medio;
        estado = EstadoCotizacion.RECHAZADA;
    }
}
