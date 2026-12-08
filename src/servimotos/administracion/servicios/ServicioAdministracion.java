package servimotos.administracion.servicios;
import servimotos.administracion.modelo.CredencialesInvalidasException;
import servimotos.administracion.modelo.Empleado;
import servimotos.administracion.persistencia.RepositorioEmpleado;
public class ServicioAdministracion {
    //Atributos
    private RepositorioEmpleado repositorioEmpleados;
    private Empleado empleadoActual;
    //metodos
    public ServicioAdministracion(RepositorioEmpleado repositorioEmpleados) {
        this.repositorioEmpleados = repositorioEmpleados;
    }
    //metodo para iniciar sesion
    public Empleado IniciarSesion(String usuario, String clave){
        Empleado empleado = repositorioEmpleados.BuscarEmpleado(usuario);
        if(empleado == null || !empleado.getClave().equals(clave)){
            throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
        }
        this.empleadoActual = empleado;
        return empleado;
    }

    //Mira quien tiene la sesion abierta
    public Empleado empleadoActual(){
        return empleadoActual;
    }

    public Empleado getEmpleadoActual() {
        return empleadoActual;
    }

    public void setEmpleadoActual(Empleado empleadoActual) {
        this.empleadoActual = empleadoActual;
    }

    public Empleado buscarEmpleado(String documento) {
        return repositorioEmpleados.buscarPorDocumento(documento);
    }
}
