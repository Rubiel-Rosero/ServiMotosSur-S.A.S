package servimotos.administracion.persistencia;
import java.util.ArrayList;
import java.util.List;

import servimotos.administracion.modelo.Empleado;
public class RepositorioEmpleado {
    List<Empleado> empleados = new ArrayList<>();
    //buscar empleado por usuario
    public Empleado BuscarEmpleado(String usuario){
        for(Empleado empleado : empleados){
            if(empleado.getUsuario().equals(usuario)){
                return empleado;
            }
        }
        return null;
    }
    public void GuardarEmpleado(Empleado empleado){
        empleados.add(empleado);
    }

    // Agregado para CU-11: buscar empleado por numero de documento.
    public Empleado buscarPorDocumento(String documento) {
        if (documento == null) {
            return null;
        }
        for (Empleado empleado : empleados) {
            if (empleado.getDocumento().equals(documento.trim())) {
                return empleado;
            }
        }
        return null;
    }
}
