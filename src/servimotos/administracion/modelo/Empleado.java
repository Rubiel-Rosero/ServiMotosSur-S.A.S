package servimotos.administracion.modelo;
import java.util.List;
import java.util.Set;
public class Empleado {
    private String nombre;
    private String documento;
    private String usuario;
    private String clave;
    private Set<Rol> roles;
    private Sede sede;
    private List<String> especialidades;
    private boolean esAprendiz;

    public Empleado(String nombre, String documento, String usuario, String clave, Set<Rol> roles, Sede sede, List<String> especialidades, boolean esAprendiz) {
        this.nombre = nombre;
        this.documento = documento;
        this.usuario = usuario;
        this.clave = clave;
        this.roles = roles;
        this.sede = sede;
        this.especialidades = especialidades;
        this.esAprendiz = esAprendiz;
    }
    public String getNombre() {
        return nombre;
    }
    public String getDocumento() {
        return documento;
    }
    public String getUsuario() {
        return usuario;
    }
    public String getClave() {
        return clave;
    }
    public Set<Rol> getRoles() {
        return roles;
    }
    public Sede getSede() {
        return sede;
    }
    public List<String> getEspecialidades() {
        return especialidades;
    }
    public boolean isEsAprendiz() {
        return esAprendiz;
    }
    //verificacion de la clave del empleado
    public boolean verificarClave(String clave) {
        return this.clave.equals(clave);
    }
}
