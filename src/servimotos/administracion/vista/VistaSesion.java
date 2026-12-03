package servimotos.administracion.vista;
import java.util.Scanner;

import servimotos.administracion.controlador.ControladorSesion;
import servimotos.administracion.modelo.CredencialesInvalidasException;
import servimotos.administracion.modelo.Empleado;
public class VistaSesion {
    ControladorSesion controladorSesion;
    Scanner teclado;
    public VistaSesion(ControladorSesion controladorSesion, Scanner teclado) {
        this.controladorSesion = controladorSesion;
        this.teclado = teclado;
    }
    public Empleado IniciarSesion(){
        System.out.print("");
        System.out.println("--------- Iniciar Sesion ---------");
        System.out.print("Usuario: ");
        String usuario = teclado.nextLine().trim();
        System.out.print("Contraseña: ");
        String clave = teclado.nextLine().trim();
        try{
            Empleado empleado = controladorSesion.iniciarSesion(usuario, clave);
            System.out.println("Sesión iniciada correctamente. Bienvenido, " + empleado.getNombre() + "- Sede" + empleado.getSede());
            return empleado;
        } catch (CredencialesInvalidasException ex) {
            System.out.println("Usuario o clave incorrectos. Por favor, inténtelo de nuevo.");
            return null;
        }
    }
}
