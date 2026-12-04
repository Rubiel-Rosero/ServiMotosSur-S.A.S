package servimotos.almacen.modelo;

// Se lanza cuando se piden mas unidades de las que quedan libres en el almacen.
public class ExistenciaInsuficienteException extends RuntimeException {

    private String codigo;
    private int solicitada;
    private int disponible;

    public ExistenciaInsuficienteException(String codigo, int solicitada, int disponible) {
        super("No alcanza el repuesto " + codigo + ": se piden " + solicitada
                + " y quedan " + disponible);
        this.codigo = codigo;
        this.solicitada = solicitada;
        this.disponible = disponible;
    }

    public String getCodigo() { return codigo; }
    public int getSolicitada() { return solicitada; }
    public int getDisponible() { return disponible; }
}
