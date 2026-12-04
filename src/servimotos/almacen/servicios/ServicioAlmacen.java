package servimotos.almacen.servicios;

import servimotos.almacen.modelo.Repuesto;
import servimotos.almacen.persistencia.RepositorioRepuestos;

// La unica puerta de entrada al almacen para los demas subsistemas.
// Recibe datos simples (codigo y cantidad), nunca clases de otro subsistema.
public class ServicioAlmacen {

    private RepositorioRepuestos repositorioRepuestos;

    public ServicioAlmacen(RepositorioRepuestos repositorioRepuestos) {
        this.repositorioRepuestos = repositorioRepuestos;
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
}
