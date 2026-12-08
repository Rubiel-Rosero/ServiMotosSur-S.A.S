package servimotos.administracion.modelo;

public enum Sede {
    SUR(true, true),
    YUMBO(false, false);
    private final boolean tienePasillo;
    private final boolean haceTrabajoDeMotor;
    
    Sede(boolean tienePasillo, boolean haceTrabajoDeMotor) {
        this.tienePasillo = tienePasillo;
        this.haceTrabajoDeMotor = haceTrabajoDeMotor;
    }

    public boolean tienePasillo(){
        return tienePasillo;
    }

    public boolean isTienePasillo() {
        return tienePasillo;
    }

    public boolean isHaceTrabajoDeMotor() {
        return haceTrabajoDeMotor;
    }
}
