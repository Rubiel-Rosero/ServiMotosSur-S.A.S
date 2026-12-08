package servimotos.ordenes.servicios;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import servimotos.almacen.modelo.ExistenciaInsuficienteException;
import servimotos.almacen.modelo.Repuesto;
import servimotos.almacen.servicios.ServicioAlmacen;
import servimotos.facturacion.servicios.ServicioFacturacion;
import servimotos.ordenes.modelo.Cotizacion;
import servimotos.ordenes.modelo.LineaDeCotizacion;
import servimotos.ordenes.modelo.LineaDeRepuesto;
import servimotos.ordenes.modelo.OrdenDeTrabajo;
import servimotos.ordenes.persistencia.RepositorioOrdenes;
import servimotos.administracion.modelo.Sede;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.Motocicleta;
import servimotos.clientes.persistencia.RepositorioClientes;
import servimotos.ordenes.modelo.AutorizacionNoVigenteExcepcion;
import servimotos.ordenes.modelo.NivelCombustible;

// Coordina el caso: busca la orden, le pide el cambio, manda a apartar al
// almacen y guarda. No revisa ninguna regla del negocio: eso lo hacen la
// orden y la cotizacion.
public class ServicioOrdenes {

    private RepositorioOrdenes repositorioOrdenes;
    private RepositorioClientes repositorioClientes;
    private ServicioAlmacen servicioAlmacen;
    private ServicioFacturacion servicioFacturacion;

    public ServicioOrdenes(RepositorioOrdenes repositorioOrdenes,
            ServicioAlmacen servicioAlmacen) {
        this(repositorioOrdenes, servicioAlmacen, new ServicioFacturacion());
    }

    public ServicioOrdenes(RepositorioOrdenes repositorioOrdenes,
            ServicioAlmacen servicioAlmacen,
            ServicioFacturacion servicioFacturacion) {
        this.repositorioOrdenes = repositorioOrdenes;
        this.servicioAlmacen = servicioAlmacen;
        this.servicioFacturacion = servicioFacturacion;
    }

    public void configurarRepositorioClientes(RepositorioClientes repositorioClientes) {
        this.repositorioClientes = repositorioClientes;
    }

    public OrdenDeTrabajo abrirOrden(String placa, String motivo, int kilometraje,
            NivelCombustible nivel, String accesorios, boolean clienteEspera,
            String posicionPasillo, Sede sede) {
        if (repositorioClientes == null) {
            throw new IllegalStateException("El repositorio de clientes no esta configurado");
        }

        Cliente cliente = repositorioClientes.buscarPorPlaca(placa);
        if (cliente == null) {
            throw new IllegalArgumentException("No existe una motocicleta con la placa " + placa);
        }
        if (!cliente.tieneAutorizacionTratamientoDatos()) {
            throw new AutorizacionNoVigenteExcepcion(cliente);
        }

        Motocicleta motocicleta = null;
        for (Motocicleta moto : cliente.getMotocicletas()) {
            if (moto.tienePlaca(placa)) {
                motocicleta = moto;
                break;
            }
        }

        int numero = repositorioOrdenes.listar().size() + 1;
        OrdenDeTrabajo orden = new OrdenDeTrabajo(numero, LocalDate.now(), cliente, motocicleta,
                motivo, kilometraje, nivel, accesorios, clienteEspera, sede, posicionPasillo);
        repositorioOrdenes.guardar(orden);
        return orden;
    }

    // CU-13 Elaborar cotizacion.
    public Cotizacion elaborarCotizacion(int numero, List<LineaDeCotizacion> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("La cotizacion debe tener al menos una linea.");
        }
        OrdenDeTrabajo o = buscarOrden(numero);
        Cotizacion q = new Cotizacion(LocalDate.now());
        for (LineaDeCotizacion linea : lineas) {
            if (linea instanceof LineaDeRepuesto) {
                LineaDeRepuesto lr = (LineaDeRepuesto) linea;
                if (!lr.esAportadoPorCliente()) {
                    int existencia = servicioAlmacen.consultarExistencia(
                            lr.getRepuesto().getCodigo(), o.getSede());
                    if (existencia < lr.getCantidad()) {
                        lr.marcarPendientePorPedir();
                    }
                }
            }
            q.agregarLinea(linea);
        }
        servicioFacturacion.liquidar(q, o.getCliente());
        o.adjuntarCotizacion(q);
        repositorioOrdenes.guardar(o);
        return q;
    }

    public Repuesto consultarRepuesto(String codigo) {
        return servicioAlmacen.consultar(codigo);
    }

    public List<Repuesto> listarRepuestos() {
        return servicioAlmacen.listarRepuestos();
    }

    // Consulta: no cambia nada. La orden entrega su cotizacion porque la contiene.
    public Cotizacion consultarCotizacion(int numero) {
        return buscarOrden(numero).getCotizacionVigente();
    }

    public OrdenDeTrabajo registrarAprobacion(int numero, List<Integer> numerosDeLinea,
            String medio) {
        OrdenDeTrabajo orden = buscarOrden(numero);
        orden.registrarAprobacion(numerosDeLinea, medio, LocalDateTime.now());
        for (LineaDeRepuesto linea : orden.repuestosPorApartar()) {
            try {
                servicioAlmacen.apartar(linea.getRepuesto().getCodigo(), linea.getCantidad());
            } catch (ExistenciaInsuficienteException e) {
                // No alcanzo: la linea queda pendiente por pedir y la
                // aprobacion sigue adelante.
                linea.marcarPendientePorPedir();
            }
        }
        repositorioOrdenes.guardar(orden);
        return orden;
    }

    public OrdenDeTrabajo registrarRechazo(int numero, String medio) {
        OrdenDeTrabajo orden = buscarOrden(numero);
        orden.registrarRechazo(medio, LocalDateTime.now());
        repositorioOrdenes.guardar(orden);
        return orden;
    }

    private OrdenDeTrabajo buscarOrden(int numero) {
        OrdenDeTrabajo orden = repositorioOrdenes.buscar(numero);
        if (orden == null) {
            throw new IllegalArgumentException("No existe la orden numero " + numero);
        }
        return orden;
    }
}
