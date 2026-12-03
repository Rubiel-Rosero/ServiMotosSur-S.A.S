package servimotos.administracion.controlador;
import servimotos.administracion.modelo.Empleado;
import servimotos.administracion.servicios.ServicioAdministracion;

public class ControladorSesion {
    ServicioAdministracion servicioAdministracion;
    public ControladorSesion(ServicioAdministracion servicioAdministracion) {
        this.servicioAdministracion = servicioAdministracion;
    }
    public Empleado iniciarSesion(String usuario, String contrasena){
        return servicioAdministracion.IniciarSesion(usuario, contrasena);
    }
}
