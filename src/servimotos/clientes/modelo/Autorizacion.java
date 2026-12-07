package servimotos.clientes.modelo;

import java.time.LocalDate;
import java.util.List;

// Autorización de tratamiento de datos 
public class Autorizacion {
    private MedioAutorizacion medio;
    private List<String> finalidades;
    private LocalDate fecha;

    public Autorizacion(MedioAutorizacion medio, List<String> finalidades, LocalDate fecha) {
        this.medio = medio;
        this.finalidades = List.copyOf(finalidades);
        this.fecha = fecha;
    }

    public MedioAutorizacion getMedio() { return medio; }
    public List<String> getFinalidades() { return finalidades; }
    public LocalDate getFecha() { return fecha; }

    public boolean estaVigente(LocalDate hoy) {
        // Regla: vigente por 1 año desde que se firmó.
        return !fecha.plusYears(1).isBefore(hoy);
    }

    @Override
    public String toString() {
        return "Autorizacion " + medio + " del " + fecha + " finalidades: " + finalidades;
    }
}