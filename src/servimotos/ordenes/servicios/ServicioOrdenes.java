package servimotos.ordenes.servicios;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import servimotos.administracion.modelo.Empleado;
import servimotos.administracion.modelo.Sede;
import servimotos.administracion.servicios.ServicioAdministracion;
import servimotos.almacen.modelo.ExistenciaInsuficienteException;
import servimotos.almacen.modelo.Repuesto;
import servimotos.almacen.servicios.ServicioAlmacen;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.servicios.ServicioClientes;
import servimotos.facturacion.servicios.ServicioFacturacion;
import servimotos.ordenes.modelo.AsignacionNoPermitidaException;
import servimotos.ordenes.modelo.AutorizacionNoVigenteExcepcion;
import servimotos.ordenes.modelo.Bahia;
import servimotos.ordenes.modelo.Cotizacion;
import servimotos.ordenes.modelo.EstadoOrden;
import servimotos.ordenes.modelo.LineaDeCotizacion;
import servimotos.ordenes.modelo.LineaDeRepuesto;
import servimotos.ordenes.modelo.OrdenDeTrabajo;
import servimotos.ordenes.persistencia.RepositorioBahias;
import servimotos.ordenes.persistencia.RepositorioOrdenes;
import servimotos.ordenes.modelo.NivelCombustible;


// Coordina el caso: busca la orden, le pide el cambio, manda a apartar al
// almacen y guarda. No revisa ninguna regla del negocio: eso lo hacen la
// orden y la cotizacion.
public class ServicioOrdenes {

    private RepositorioOrdenes repositorioOrdenes;
    private ServicioAlmacen servicioAlmacen;
    private ServicioFacturacion servicioFacturacion;
    private ServicioClientes servicioClientes;
    private ServicioAdministracion servicioAdministracion;
    private RepositorioBahias repositorioBahias;

    public ServicioOrdenes(RepositorioOrdenes repositorioOrdenes,
            ServicioAlmacen servicioAlmacen, ServicioFacturacion servicioFacturacion,
            ServicioClientes servicioClientes, ServicioAdministracion servicioAdministracion) {
        this(repositorioOrdenes, servicioAlmacen, servicioFacturacion, servicioClientes,
                servicioAdministracion, null);
    }

    public ServicioOrdenes(RepositorioOrdenes repositorioOrdenes,
            ServicioAlmacen servicioAlmacen, ServicioFacturacion servicioFacturacion,
            ServicioClientes servicioClientes, ServicioAdministracion servicioAdministracion,
            RepositorioBahias repositorioBahias) {
        this.repositorioOrdenes = repositorioOrdenes;
        this.servicioAlmacen = servicioAlmacen;
        this.servicioFacturacion = servicioFacturacion;
        this.servicioClientes = servicioClientes;
        this.servicioAdministracion = servicioAdministracion;
        this.repositorioBahias = repositorioBahias;
    }

    public void configurarDependenciasAsignacion(RepositorioBahias repositorioBahias,
            ServicioAdministracion servicioAdministracion) {
        this.repositorioBahias = repositorioBahias;
        this.servicioAdministracion = servicioAdministracion;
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
        public List<OrdenDeTrabajo> ordenesCerradas(String placa, LocalDate desde, LocalDate hasta) {
        List<OrdenDeTrabajo> resultado = new java.util.ArrayList<>();
        for (OrdenDeTrabajo o : repositorioOrdenes.listar()) {
            if (o.getMotocicleta().getPlaca().equalsIgnoreCase(placa)
                    && o.getEstado() == EstadoOrden.TERMINADA
                    && o.getFechaTerminacion() != null
                    && !o.getFechaTerminacion().isBefore(desde)
                    && !o.getFechaTerminacion().isAfter(hasta)) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    public OrdenDeTrabajo abrirOrden(String placa, String motivo, int kilometraje, NivelCombustible nivelCombustible, String accesorios, boolean clienteEspera, String posicionPasillo){
        Cliente cliente = servicioClientes.buscarPorPlaca(placa);
        if(cliente == null){
            throw new IllegalArgumentException("La placa " + placa + " no esta registrada");
        }
        if(!cliente.tieneAutorizacionVigente(LocalDate.now())){
            throw new AutorizacionNoVigenteExcepcion(cliente);
        }
        Empleado asesor = servicioAdministracion.empleadoActual();

        OrdenDeTrabajo orden = new OrdenDeTrabajo(repositorioOrdenes.siguienteNumero(), LocalDate.now(), cliente, cliente.getMotocicleta(placa), motivo, kilometraje, nivelCombustible, accesorios, clienteEspera, asesor.getSede(), posicionPasillo);
        repositorioOrdenes.guardar(orden);
        return orden;
    }

    // CU-11: ordenes pendientes de asignar en la sede.
    public List<OrdenDeTrabajo> consultarCola(Sede sede) {
        return repositorioOrdenes.listarPendientes(sede);
    }

    public List<Bahia> listarBahias(Sede sede) {
        if (repositorioBahias == null) {
            return List.of();
        }
        return repositorioBahias.listarPorSede(sede);
    }

    // CU-11: asigna mecanico, bahia y supervisor (si aplica) a la orden.
    public OrdenDeTrabajo asignar(int numero, String documentoMecanico, int numeroBahia,
            String documentoSupervisor) {
        OrdenDeTrabajo orden = buscarOrden(numero);

        Empleado mecanico = (servicioAdministracion != null)
                ? servicioAdministracion.buscarEmpleado(documentoMecanico) : null;

        Empleado supervisor = null;
        if (documentoSupervisor != null && !documentoSupervisor.isBlank()) {
            supervisor = (servicioAdministracion != null)
                    ? servicioAdministracion.buscarEmpleado(documentoSupervisor) : null;
            if (supervisor == null) {
                throw new AsignacionNoPermitidaException(
                        "No existe un supervisor con el documento " + documentoSupervisor + ".");
            }
        }

        Bahia bahia = (repositorioBahias != null)
                ? repositorioBahias.buscar(numeroBahia, orden.getSede()) : null;

        orden.asignar(mecanico, bahia, supervisor);
        repositorioOrdenes.guardar(orden);
        return orden;
    }

    // CU-16: lista ordenes activas asignadas al mecanico.
    public List<OrdenDeTrabajo> listarAsignadas(String documentoMecanico) {
        return repositorioOrdenes.listarPorMecanico(documentoMecanico);
    }

    // CU-16: registra avance de servicios y cierra la orden si todos los aprobados estan terminados.
    public OrdenDeTrabajo registrarAvance(int numero, List<Integer> numerosDeLinea) {
        OrdenDeTrabajo orden = buscarOrden(numero);
        orden.registrarAvance(numerosDeLinea);
        repositorioOrdenes.guardar(orden);
        orden.cerrarTrabajo();
        repositorioOrdenes.guardar(orden);
        return orden;
    }
}
