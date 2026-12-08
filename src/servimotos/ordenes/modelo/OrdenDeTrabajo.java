package servimotos.ordenes.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import servimotos.administracion.modelo.Empleado;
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
    private Empleado mecanicoAsignado;
    private Empleado supervisor;
    private Bahia bahiaAsignada;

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
        if(!sede.tienePasillo() && posicionPasillo != null && !posicionPasillo.trim().isEmpty()){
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
    public Empleado getMecanicoAsignado() { return mecanicoAsignado; }
    public Empleado getSupervisor() { return supervisor; }
    public Bahia getBahiaAsignada() { return bahiaAsignada; }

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

    // Detecta si la orden requiere trabajo de motor (por motivo de ingreso o servicios cotizados).
    public boolean requiereTrabajoDeMotor() {
        if (motivoIngreso != null && motivoIngreso.toLowerCase().contains("motor")) {
            return true;
        }
        if (cotizacion != null) {
            for (LineaDeCotizacion linea : cotizacion.getLineas()) {
                if (linea instanceof LineaDeServicio) {
                    String desc = linea.getDescripcion();
                    if (desc != null && desc.toLowerCase().contains("motor")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // CU-11: asigna mecanico, bahia y supervisor (si es aprendiz).
    // Permite asignar una orden recien abierta (Abierta -> Asignada) o ya aprobada sin asignar.
    public void asignar(Empleado mecanico, Bahia bahia, Empleado supervisor) {
        boolean puedeAsignar = (estado == EstadoOrden.ABIERTA || estado == EstadoOrden.APROBADA)
                && mecanicoAsignado == null && bahiaAsignada == null;
        if (!puedeAsignar) {
            throw new TransicionNoPermitidaException(estado, "asignar");
        }
        if (mecanico == null) {
            throw new AsignacionNoPermitidaException("No existe un mecanico con ese documento.");
        }
        if (bahia == null || bahia.getSede() != this.sede) {
            throw new AsignacionNoPermitidaException("La bahia indicada no existe en la sede " + this.sede + ".");
        }
        if (bahia.isOcupada()) {
            throw new AsignacionNoPermitidaException("La bahia " + bahia.getNumero() + " ya se encuentra ocupada.");
        }
        // RN-19 / RN-21: trabajo de motor solo en la bahia 5 de Sede SUR.
        if (requiereTrabajoDeMotor() && !bahia.admiteTrabajoDeMotor()) {
            throw new AsignacionNoPermitidaException(
                    "Regla RN-12: el trabajo de motor solo puede realizarse en la bahia 5 de la Sede Sur.");
        }
        // RN-20: aprendiz requiere supervisor asignado (que no sea aprendiz ni el mismo).
        if (mecanico.isEsAprendiz() && supervisor == null) {
            throw new AsignacionNoPermitidaException(
                    "Regla RN-11: un mecanico aprendiz requiere un supervisor asignado.");
        }
        if (supervisor != null && supervisor.isEsAprendiz()) {
            throw new AsignacionNoPermitidaException("El supervisor asignado no puede ser un aprendiz.");
        }
        if (supervisor != null && supervisor.getDocumento().equals(mecanico.getDocumento())) {
            throw new AsignacionNoPermitidaException("Un mecanico no puede ser su propio supervisor.");
        }

        this.mecanicoAsignado = mecanico;
        this.bahiaAsignada = bahia;
        this.supervisor = supervisor;
        bahia.ocupar();
        if (this.estado == EstadoOrden.ABIERTA) {
            this.estado = EstadoOrden.ASIGNADA;
        }
    }

    // CU-16: marca como terminadas las lineas de servicio aprobadas indicadas.
    public void registrarAvance(List<Integer> numerosDeLinea) {
        if (estado != EstadoOrden.APROBADA) {
            throw new TransicionNoPermitidaException(estado, "registrar avance");
        }
        if (cotizacion == null || numerosDeLinea == null) {
            return;
        }
        List<LineaDeCotizacion> lineas = cotizacion.getLineas();
        List<LineaDeServicio> porMarcar = new ArrayList<>();
        for (int num : numerosDeLinea) {
            int indice = num - 1;
            if (indice >= 0 && indice < lineas.size()) {
                LineaDeCotizacion linea = lineas.get(indice);
                if (linea instanceof LineaDeServicio) {
                    if (!linea.estaAprobado()) {
                        throw new TrabajoSinAprobarException(
                                "El servicio \"" + linea.getDescripcion() + "\" no esta aprobado por el cliente.");
                    }
                    porMarcar.add((LineaDeServicio) linea);
                }
            }
        }
        for (LineaDeServicio ls : porMarcar) {
            ls.marcarTerminada();
        }
    }

    // CU-16: Aprobada -> Terminada. Verifica que todos los servicios aprobados esten terminados.
    public void cerrarTrabajo() {
        if (estado != EstadoOrden.APROBADA) {
            throw new TransicionNoPermitidaException(estado, "cerrar trabajo");
        }
        if (cotizacion != null) {
            for (LineaDeCotizacion linea : cotizacion.getLineas()) {
                if (linea.estaAprobado() && linea instanceof LineaDeServicio) {
                    LineaDeServicio ls = (LineaDeServicio) linea;
                    if (!ls.estaTerminado()) {
                        throw new TrabajoSinAprobarException(
                                "Aun falta terminar el servicio aprobado: " + ls.getDescripcion());
                    }
                }
            }
        }
        if (bahiaAsignada != null) {
            bahiaAsignada.liberar();
        }
        this.fechaTerminacion = LocalDate.now();
        this.estado = EstadoOrden.TERMINADA;
    }

    @Override
    public String toString() {
        return "OT-" + numero + " " + motocicleta.getPlaca() + " - " + estado;
    }
}
