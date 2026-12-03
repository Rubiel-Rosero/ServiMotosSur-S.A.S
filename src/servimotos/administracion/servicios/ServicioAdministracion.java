package servimotos.administracion.servicios;
import servimotos.administracion.modelo.CredencialesInvalidasException;
import servimotos.administracion.modelo.Empleado;
import servimotos.administracion.persistencia.RepositorioEmpleado;
public class ServicioAdministracion {
    //Atributos
    private RepositorioEmpleado repositorioEmpleados;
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
        return empleado;
    }
}
