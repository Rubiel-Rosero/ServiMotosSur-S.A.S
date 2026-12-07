package servimotos.ordenes.modelo;
//Cuando los datos con los que se quiere abrir la orden no sirven
public class RecepcionInvalidaExcepcion extends RuntimeException{
    public RecepcionInvalidaExcepcion(String motivo){
        super(motivo);
    }
}
