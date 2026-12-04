package servimotos.almacen.persistencia;

import java.util.ArrayList;
import java.util.List;
import servimotos.almacen.modelo.Repuesto;

// Guarda los repuestos en memoria. Aisla al resto del programa de como
// estan almacenados.
public class RepositorioRepuestos {

    private List<Repuesto> repuestos = new ArrayList<>();

    // Devuelve null si el codigo no existe: quien pregunta decide que hacer.
    public Repuesto buscar(String codigo) {
        for (Repuesto repuesto : repuestos) {
            if (repuesto.getCodigo().equalsIgnoreCase(codigo)) {
                return repuesto;
            }
        }
        return null;
    }

    // Si el repuesto ya esta en la lista no se agrega otra vez: se guardan
    // los cambios que se le hayan hecho, como lo que quedo apartado.
    public void guardar(Repuesto repuesto) {
        if (!repuestos.contains(repuesto)) {
            repuestos.add(repuesto);
        }
    }

    public List<Repuesto> listar() {
        return repuestos;
    }
}
