package servimotos.ordenes.persistencia;

import java.util.ArrayList;
import java.util.List;
import servimotos.administracion.modelo.Sede;
import servimotos.ordenes.modelo.EstadoOrden;
import servimotos.ordenes.modelo.OrdenDeTrabajo;

// Guarda las ordenes de trabajo en memoria.
public class RepositorioOrdenes {

    private List<OrdenDeTrabajo> ordenes = new ArrayList<>();

    // Devuelve null si el numero no existe.
    public OrdenDeTrabajo buscar(int numero) {
        for (OrdenDeTrabajo orden : ordenes) {
            if (orden.getNumero() == numero) {
                return orden;
            }
        }
        return null;
    }

    // Si la orden ya esta en la lista no se agrega otra vez: se guardan los
    // cambios que se le hayan hecho, como su nuevo estado.
    public void guardar(OrdenDeTrabajo orden) {
        if (!ordenes.contains(orden)) {
            ordenes.add(orden);
        }
    }

    public List<OrdenDeTrabajo> listar() {
        return ordenes;
    }
    //El numero de orden es unico en la empresa
    public int siguienteNumero(){
        int mayor = 0;
        for(OrdenDeTrabajo orden : ordenes){
            if(orden.getNumero() > mayor){
                mayor = orden.getNumero();
            }
        }
        return mayor + 1;
    }

    // CU-11: lista ordenes pendientes por asignar de la sede, priorizando clienteEspera.
    public List<OrdenDeTrabajo> listarPendientes(Sede sede) {
        List<OrdenDeTrabajo> pendientes = new ArrayList<>();
        for (OrdenDeTrabajo orden : ordenes) {
            if (estaPendienteDeAsignar(orden, sede) && orden.esClienteEspera()) {
                pendientes.add(orden);
            }
        }
        for (OrdenDeTrabajo orden : ordenes) {
            if (estaPendienteDeAsignar(orden, sede) && !orden.esClienteEspera()) {
                pendientes.add(orden);
            }
        }
        return pendientes;
    }

    private boolean estaPendienteDeAsignar(OrdenDeTrabajo orden, Sede sede) {
        if (orden.getSede() != sede || orden.getMecanicoAsignado() != null) {
            return false;
        }
        return orden.getEstado() == EstadoOrden.ABIERTA || orden.getEstado() == EstadoOrden.APROBADA;
    }

    // CU-16: lista las ordenes activas asignadas al mecanico indicado.
    public List<OrdenDeTrabajo> listarPorMecanico(String documentoMecanico) {
        List<OrdenDeTrabajo> asignadas = new ArrayList<>();
        if (documentoMecanico == null) {
            return asignadas;
        }
        for (OrdenDeTrabajo orden : ordenes) {
            if (orden.getMecanicoAsignado() != null
                    && orden.getMecanicoAsignado().getDocumento().equals(documentoMecanico.trim())
                    && orden.getEstado() != EstadoOrden.TERMINADA
                    && orden.getEstado() != EstadoOrden.RECHAZADA) {
                asignadas.add(orden);
            }
        }
        return asignadas;
    }
}
