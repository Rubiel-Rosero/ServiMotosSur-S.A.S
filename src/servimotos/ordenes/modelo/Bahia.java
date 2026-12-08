package servimotos.ordenes.modelo;

import servimotos.administracion.modelo.Sede;

// RN-19 / RN-20: controla ocupacion y regla de trabajo de motor por sede y bahia.
public class Bahia {

    private int numero;
    private Sede sede;
    private boolean permiteTrabajoMotor;
    private boolean ocupada;

    public Bahia(int numero, Sede sede, boolean permiteTrabajoMotor) {
        this.numero = numero;
        this.sede = sede;
        this.permiteTrabajoMotor = permiteTrabajoMotor;
        this.ocupada = false;
    }

    public int getNumero() {
        return numero;
    }

    public Sede getSede() {
        return sede;
    }

    public boolean isPermiteTrabajoMotor() {
        return permiteTrabajoMotor;
    }

    public boolean isOcupada() {
        return ocupada;
    }

    // Verifica si tanto la sede como la bahia admiten trabajos de motor.
    public boolean admiteTrabajoDeMotor() {
        return sede != null && sede.isHaceTrabajoDeMotor() && permiteTrabajoMotor;
    }

    public void ocupar() {
        this.ocupada = true;
    }

    public void liberar() {
        this.ocupada = false;
    }

    @Override
    public String toString() {
        return "Bahia " + numero + " (" + sede + ") - " + (ocupada ? "OCUPADA" : "LIBRE")
                + (admiteTrabajoDeMotor() ? " [Motor]" : "");
    }
}
