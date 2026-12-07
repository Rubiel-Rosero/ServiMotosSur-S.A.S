package servimotos.almacen.servicios;

import java.util.List;
import servimotos.administracion.modelo.Sede;
import servimotos.almacen.modelo.Repuesto;
import servimotos.almacen.persistencia.RepositorioRepuestos;

// La unica puerta de entrada al almacen para los demas subsistemas.
// Recibe datos simples (codigo y cantidad), nunca clases de otro subsistema.
public class ServicioAlmacen {

    private RepositorioRepuestos repositorioRepuestos;

    public ServicioAlmacen(RepositorioRepuestos repositorioRepuestos) {
        this.repositorioRepuestos = repositorioRepuestos;
    }

    // Consulta la existencia disponible de un repuesto en la sede.
    // Supuesto MVP (deuda tecnica RN-14): se recibe la sede por contrato, pero el
    // MVP maneja un unico inventario global sin discriminar existencias por sede.
    public int consultarExistencia(String codigo, Sede sede) {
        Repuesto repuesto = repositorioRepuestos.buscar(codigo);
        if (repuesto == null) {
            return 0;
        }
        return repuesto.getDisponible();
    }

    // Aparta unidades de un repuesto. Si no alcanza, el repuesto lanza la
    // excepcion y el almacen la deja subir sin tocarla.
    public void apartar(String codigo, int cantidad) {
        Repuesto repuesto = repositorioRepuestos.buscar(codigo);
        if (repuesto == null) {
            throw new IllegalArgumentException("No existe el repuesto " + codigo);
        }
        repuesto.apartar(cantidad);
        repositorioRepuestos.guardar(repuesto);
    }

    public Repuesto consultar(String codigo) {
        return repositorioRepuestos.buscar(codigo);
    }

    public List<Repuesto> listarRepuestos() {
        return repositorioRepuestos.listar();
    }
}
