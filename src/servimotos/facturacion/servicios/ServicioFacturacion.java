package servimotos.facturacion.servicios;

import servimotos.clientes.modelo.Cliente;
import servimotos.ordenes.modelo.Cotizacion;

// Servicio de facturacion: liquida la cotizacion para el cliente indicado.
public class ServicioFacturacion {

    public double liquidar(Cotizacion q, Cliente cliente) {
        if (q == null) {
            throw new IllegalArgumentException("La cotizacion no puede ser nula.");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        return q.getTotal();
    }
}
