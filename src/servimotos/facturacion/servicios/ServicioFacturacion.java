package servimotos.facturacion.servicios;

import servimotos.clientes.modelo.Cliente;
import servimotos.ordenes.modelo.Cotizacion;

// Servicio de facturacion: liquida la cotizacion para el cliente indicado.
public class ServicioFacturacion {

    // Porcentaje de descuento aplicado a clientes de tipo FLOTA.
    private static final double PORCENTAJE_DESCUENTO_FLOTA = 0.10;

    public double liquidar(Cotizacion q, Cliente cliente) {
        if (q == null) {
            throw new IllegalArgumentException("La cotizacion no puede ser nula.");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (cliente.esFlota()) {
            double descuento = q.getSubtotal() * PORCENTAJE_DESCUENTO_FLOTA;
            q.aplicarDescuento(descuento);
        } else {
            q.aplicarDescuento(null);
        }
        return q.getTotal();
    }
}
