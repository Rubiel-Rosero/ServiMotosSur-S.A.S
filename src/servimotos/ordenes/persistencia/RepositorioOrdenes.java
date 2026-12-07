package servimotos.ordenes.persistencia;

import java.util.ArrayList;
import java.util.List;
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
}
