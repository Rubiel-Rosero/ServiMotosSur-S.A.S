package servimotos.ordenes.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import servimotos.administracion.modelo.Sede;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.Motocicleta;

// La orden de trabajo. Es la dueña de su estado: nadie se lo cambia desde
// afuera, cada cambio tiene su propio metodo con su regla.
public class OrdenDeTrabajo {

    private int numero;
    private LocalDate fechaIngreso;
    private String motivoIngreso;
    private int kilometraje;
    private NivelCombustible nivelCombustible;
    private String accesorios;
    private boolean clienteEspera;
    private Sede sede;
    private String posicionPasillo;
    private EstadoOrden estado;
    private LocalDate fechaTerminacion;
    private Cliente cliente;
    private Motocicleta motocicleta;
    private Cotizacion cotizacion;

    public OrdenDeTrabajo(int numero, LocalDate fechaIngreso, Cliente cliente,
            Motocicleta motocicleta, String motivoIngreso, int kilometraje,
            NivelCombustible nivelCombustible, String accesorios,
            boolean clienteEspera, Sede sede, String posicionPasillo) {
        if(motivoIngreso == null || motivoIngreso.trim().isEmpty()){
            throw new RecepcionInvalidaExcepcion("El motivo de ingreso es obligatorio, en las palabras del cliente");
        }
        if(sede.tienePasillo() && (posicionPasillo == null || posicionPasillo.trim().isEmpty())){
            throw new RecepcionInvalidaExcepcion("En la sede " + sede + " hay que indicar la posicion en el pasillo");
        }
        if(!sede.tienePasillo() && posicionPasillo != null){
            throw new RecepcionInvalidaExcepcion("La sede " + sede + " no tiene pasillo");
        }
        this.numero = numero;
        this.fechaIngreso = fechaIngreso;
        this.cliente = cliente;
        this.motocicleta = motocicleta;
        this.motivoIngreso = motivoIngreso;
        this.kilometraje = kilometraje;
        this.nivelCombustible = nivelCombustible;
        this.accesorios = accesorios;
        this.clienteEspera = clienteEspera;
        this.sede = sede;
        this.posicionPasillo = posicionPasillo;
        this.estado = EstadoOrden.ABIERTA;
    }

    public int getNumero() { return numero; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public String getMotivoIngreso() { return motivoIngreso; }
    public int getKilometraje() { return kilometraje; }
    public NivelCombustible getNivelCombustible() { return nivelCombustible; }
    public String getAccesorios() { return accesorios; }
    public boolean esClienteEspera() { return clienteEspera; }
    public Sede getSede() { return sede; }
    public String getPosicionPasillo() { return posicionPasillo; }
    public EstadoOrden getEstado() { return estado; }
    public LocalDate getFechaTerminacion() { return fechaTerminacion; }
    public Cliente getCliente() { return cliente; }
    public Motocicleta getMotocicleta() { return motocicleta; }

    // La orden conoce su cotizacion porque la contiene.
    public Cotizacion getCotizacionVigente() {
        return cotizacion;
    }

    // Abierta o Asignada -> Cotizada. Solo se permite cotizar en esos estados.
    public void adjuntarCotizacion(Cotizacion cotizacion) {
        if (estado != EstadoOrden.ABIERTA && estado != EstadoOrden.ASIGNADA) {
            throw new TransicionNoPermitidaException(estado, "cotizar");
        }
        this.cotizacion = cotizacion;
        this.estado = EstadoOrden.COTIZADA;
    }

    // Cotizada -> Aprobada. La orden revisa su propio estado y le pasa el
    // resto a la cotizacion, que es la que sabe de vigencia y de lineas.
    public void registrarAprobacion(List<Integer> numerosDeLinea, String medio,
            LocalDateTime ahora) {
        if (estado != EstadoOrden.COTIZADA) {
            throw new TransicionNoPermitidaException(estado, "aprobar");
        }
        getCotizacionVigente().registrarAprobacion(numerosDeLinea, medio, ahora);
        estado = EstadoOrden.APROBADA;
    }

    // Cotizada -> Rechazada. Aqui no se aparta ningun repuesto.
    public void registrarRechazo(String medio, LocalDateTime ahora) {
        if (estado != EstadoOrden.COTIZADA) {
            throw new TransicionNoPermitidaException(estado, "rechazar");
        }
        getCotizacionVigente().registrarRechazo(medio, ahora);
        estado = EstadoOrden.RECHAZADA;
    }

    // Las lineas de repuesto que el cliente aprobo y que todavia no quedaron
    // pendientes por pedir: son las que hay que ir a apartar al almacen.
    public List<LineaDeRepuesto> repuestosPorApartar() {
        List<LineaDeRepuesto> porApartar = new ArrayList<>();
        if (cotizacion == null) {
            return porApartar;
        }
        for (LineaDeCotizacion linea : cotizacion.getLineas()) {
            if (linea instanceof LineaDeRepuesto) {
                LineaDeRepuesto lr = (LineaDeRepuesto) linea;
                if (lr.estaAprobado() && !lr.estaPendientePorPedir()) {
                    porApartar.add(lr);
                }
            }
        }
        return porApartar;
    }

    @Override
    public String toString() {
        return "OT-" + numero + " " + motocicleta.getPlaca() + " - " + estado;
    }
}
