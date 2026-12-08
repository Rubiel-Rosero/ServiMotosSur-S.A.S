package servimotos.clientes.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Autorizacion {
    private final MedioAutorizacion medio;
    private final List<String> finalidades;
    private final LocalDate fechaRegistro;

    public Autorizacion(MedioAutorizacion medio, List<String> finalidades, LocalDate fechaRegistro) {
        if (medio == null) {
            throw new IllegalArgumentException("El medio de autorizacion es obligatorio");
        }
        if (finalidades == null || finalidades.isEmpty()) {
            throw new IllegalArgumentException("Debe indicar al menos una finalidad");
        }
        if (fechaRegistro == null) {
            throw new IllegalArgumentException("La fecha de registro es obligatoria");
        }

        this.medio = medio;
        this.finalidades = new ArrayList<>(finalidades);
        this.fechaRegistro = fechaRegistro;
    }

    public MedioAutorizacion getMedio() {
        return medio;
    }

    public List<String> getFinalidades() {
        return Collections.unmodifiableList(finalidades);
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public boolean estaVigente(LocalDate hoy) {
        if (hoy == null) {
            return false;
        }
        LocalDate fechaFin = fechaRegistro.plusYears(1);
        return !hoy.isBefore(fechaRegistro) && !hoy.isAfter(fechaFin);
    }

    @Override
    public String toString() {
        return medio + " desde " + fechaRegistro + " - finalidades: " + finalidades;
    }
}
