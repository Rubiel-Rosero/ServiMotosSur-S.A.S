package servimotos.clientes.modelo;
// Una moto del taller, identificada por su placa.
public class Motocicleta {
    private String placa;
    private String marca;
    private String linea;
    private int cilindraje;
    private String color;
    private String motor;
    private String chasis;

    public Motocicleta(String placa, String marca, String linea, int cilindraje, String color, String motor, String chasis) {
        this.placa = normalizarPlaca(placa);
        this.marca = marca;
        this.linea = linea;
        this.cilindraje = cilindraje;
        this.color = color;
        this.motor = motor;
        this.chasis = chasis;
    }

    public String getPlaca() {
        return placa;
    }
    public String getMarca() {
        return marca;
    }
    public String getLinea() {
        return linea;
    }
    public int getCilindraje() {
        return cilindraje;
    }
    public String getColor() {
        return color;
    }
    public String getMotor() {
        return motor;
    }
    public String getChasis() {
        return chasis;
    }

    public boolean tienePlaca(String otraPlaca) {
        return this.placa.equals(normalizarPlaca(otraPlaca));
    }
    // buscar escribiendo solo el comienzo de la placa
    public boolean placaEmpiezaPor(String comienzo){
        return this.placa.startsWith(normalizarPlaca(comienzo));
    }
    // La placa se guarda siempre igual, sin espacios ni guiones y en mayuscula,
    // para que "abc-12d" y "ABC12D" no se tomen como dos motos distintas.
    public static String normalizarPlaca(String placa) {
        if (placa == null) {
            return "";
        }
        return placa.trim().replace(" ", "").replace("-", "").toUpperCase();
    }

    @Override
    public String toString() {
        return placa + " - " + marca + " " + linea + " " + cilindraje + "cc " + color;
    }
}
