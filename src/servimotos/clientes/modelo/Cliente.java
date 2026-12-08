package servimotos.clientes.modelo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
// Un cliente del taller. Puede ser una persona o una empresa de flota.
public class Cliente {
    private String documento;
    private String nombre;
    private String telefono;
    private String direccion;
    private TipoCliente tipo;
    private String contactoFlota;
    private Integer plazoDePagoDias;
    private LocalDate clienteDesde;
    private List<Motocicleta> motocicletas;
    private boolean autorizacionTratamientoDatos;
    private Autorizacion autorizacion;

    public Cliente(String documento, String nombre, String telefono, String direccion, TipoCliente tipo, String contactoFlota, Integer plazoDePagoDias, LocalDate clienteDesde) {
        this.documento = documento;
        this.nombre = nombre;
        this.telefono = telefono;
        this.direccion = direccion;
        this.tipo = tipo;
        this.contactoFlota = contactoFlota;
        this.plazoDePagoDias = plazoDePagoDias;
        this.clienteDesde = clienteDesde;
        this.motocicletas = new ArrayList<>();
        this.autorizacionTratamientoDatos = false;
    }

    public String getDocumento() {
        return documento;
    }
    public String getNombre() {
        return nombre;
    }
    public String getTelefono() {
        return telefono;
    }
    public String getDireccion() {
        return direccion;
    }
    public TipoCliente getTipo() {
        return tipo;
    }
    public String getContactoFlota() {
        return contactoFlota;
    }
    public Integer getPlazoDePagoDias() {
        return plazoDePagoDias;
    }
    public LocalDate getClienteDesde() {
        return clienteDesde;
    }
    public List<Motocicleta> getMotocicletas() {
        return motocicletas;
    }

    public boolean tieneAutorizacionTratamientoDatos() {
        return autorizacionTratamientoDatos;
    }

    public void registrarAutorizacionTratamientoDatos() {
        this.autorizacionTratamientoDatos = true;
    }

    public Autorizacion registrarAutorizacion(MedioAutorizacion medio, List<String> finalidades, LocalDate fecha) {
        this.autorizacion = new Autorizacion(medio, finalidades, fecha);
        this.autorizacionTratamientoDatos = true;
        return this.autorizacion;
    }

    public Autorizacion getAutorizacion() {
        return autorizacion;
    }

    public boolean tieneAutorizacionVigente(LocalDate hoy) {
        return autorizacion != null && autorizacion.estaVigente(hoy);
    }

    // Las empresas de flota pagan a credito y tienen persona de contacto.
    public boolean esFlota() {
        return tipo == TipoCliente.FLOTA;
    }

    public void agregarMotocicleta(Motocicleta m) {
        motocicletas.add(m);
    }

    public Motocicleta getMotocicleta(String placa) {
        for (Motocicleta motocicleta : motocicletas) {
            if (motocicleta.tienePlaca(placa)) {
                return motocicleta;
            }
        }
        return null;
    }

    public boolean tieneMoto(String placa) {
        for (Motocicleta m : motocicletas) {
            if (m.tienePlaca(placa)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean coincideCon(String criterio){
        if(documento.equalsIgnoreCase(criterio)){
            return true;
        }
        for(Motocicleta m : motocicletas){
            if(m.placaEmpiezaPor(criterio)){
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return nombre + " (" + documento + ")";
    }
}
