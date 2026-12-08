package servimotos.ordenes.persistencia;

import java.util.ArrayList;
import java.util.List;
import servimotos.administracion.modelo.Sede;
import servimotos.ordenes.modelo.Bahia;

// Guarda las bahias del taller en memoria.
public class RepositorioBahias {

    private List<Bahia> bahias = new ArrayList<>();

    public Bahia buscar(int numero) {
        for (Bahia bahia : bahias) {
            if (bahia.getNumero() == numero) {
                return bahia;
            }
        }
        return null;
    }

    public Bahia buscar(int numero, Sede sede) {
        for (Bahia bahia : bahias) {
            if (bahia.getNumero() == numero && bahia.getSede() == sede) {
                return bahia;
            }
        }
        return null;
    }

    public void guardar(Bahia bahia) {
        if (!bahias.contains(bahia)) {
            bahias.add(bahia);
        }
    }

    public List<Bahia> listar() {
        return bahias;
    }

    public List<Bahia> listarPorSede(Sede sede) {
        List<Bahia> resultado = new ArrayList<>();
        for (Bahia bahia : bahias) {
            if (bahia.getSede() == sede) {
                resultado.add(bahia);
            }
        }
        return resultado;
    }
}
