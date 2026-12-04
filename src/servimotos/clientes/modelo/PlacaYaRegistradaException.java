package servimotos.clientes.modelo;

// Se lanza cuando la placa ya pertenece a otro cliente.
// Lleva adentro ese propietario para poder mostrarselo al asesor.
public class PlacaYaRegistradaException extends RuntimeException {
    private Cliente propietario;

    public PlacaYaRegistradaException(Cliente propietario) {
        super("La placa ya esta registrada a nombre de " + propietario);
        this.propietario = propietario;
    }

    public Cliente getPropietario() {
        return propietario;
    }
}
