package servimotos.datosArranque;
import java.util.EnumSet;
import java.util.List;

import servimotos.administracion.modelo.Empleado;
import servimotos.administracion.modelo.Rol;
import servimotos.administracion.modelo.Sede;
import servimotos.administracion.persistencia.RepositorioEmpleado;
public class DatosArranque {
    private RepositorioEmpleado repositorioEmpleados;
    public DatosArranque(RepositorioEmpleado repositorioEmpleados) {
        this.repositorioEmpleados = repositorioEmpleados;
    }
    //metodo para cargar datos de arranque
    public void cargarDatosDeArranque() {
        // Crear empleados de ejemplo
        cargarEmpleados();
    }
    public void cargarEmpleados(){
        empleado("samuel", "110841", "samuelcp3", EnumSet.of(Rol.ADMINISTRADOR), Sede.SUR,List.of("administración", "contabilidad"), true);
    }
    //metodo para crear un empleado
    private void empleado(String nombre, String documento, String usuario, EnumSet<Rol> roles, Sede sede, List<String> especialidades, boolean esAprendiz) {
        repositorioEmpleados.GuardarEmpleado(new Empleado(nombre, documento, usuario, "1234", roles, sede, especialidades, esAprendiz));
    }
}
