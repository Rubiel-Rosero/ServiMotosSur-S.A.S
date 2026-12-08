package servimotos.datosArranque;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import servimotos.administracion.modelo.Empleado;
import servimotos.administracion.modelo.Rol;
import servimotos.administracion.modelo.Sede;
import servimotos.administracion.persistencia.RepositorioEmpleado;
import servimotos.almacen.modelo.Repuesto;
import servimotos.almacen.modelo.Servicio;
import servimotos.almacen.persistencia.RepositorioRepuestos;
import servimotos.clientes.modelo.Cliente;
import servimotos.clientes.modelo.Motocicleta;
import servimotos.clientes.modelo.TipoCliente;
import servimotos.clientes.persistencia.RepositorioClientes;
import servimotos.ordenes.modelo.Cotizacion;
import servimotos.ordenes.modelo.LineaDeRepuesto;
import servimotos.ordenes.modelo.LineaDeServicio;
import servimotos.ordenes.modelo.NivelCombustible;
import servimotos.ordenes.modelo.OrdenDeTrabajo;
import servimotos.ordenes.persistencia.RepositorioOrdenes;

// Datos de ejemplo para poder probar la aplicacion sin registrarlo todo a mano.
// No hace parte de ningun caso de uso.
public class DatosArranque {

    private RepositorioEmpleado repositorioEmpleados;
    private RepositorioClientes repositorioClientes;
    private RepositorioRepuestos repositorioRepuestos;
    private RepositorioOrdenes repositorioOrdenes;

    public DatosArranque(RepositorioEmpleado repositorioEmpleados,
        RepositorioClientes repositorioClientes,
        RepositorioRepuestos repositorioRepuestos,
        RepositorioOrdenes repositorioOrdenes) {
        this.repositorioEmpleados = repositorioEmpleados;
        this.repositorioClientes = repositorioClientes;
        this.repositorioRepuestos = repositorioRepuestos;
        this.repositorioOrdenes = repositorioOrdenes;
    }

    public void cargarDatosDeArranque() {
        cargarEmpleados();
        cargarRepuestos();
        cargarOrdenCotizada();
        cargarOrdenAbierta();
    }

    public void cargarEmpleados() {
        empleado("samuel", "110841", "samuelcp3", EnumSet.of(Rol.ADMINISTRADOR), Sede.SUR,
                List.of("administracion", "contabilidad"), true);
    }

    private void empleado(String nombre, String documento, String usuario, EnumSet<Rol> roles,
            Sede sede, List<String> especialidades, boolean esAprendiz) {
        repositorioEmpleados.GuardarEmpleado(new Empleado(nombre, documento, usuario, "1234",
                roles, sede, especialidades, esAprendiz));
    }

    private void cargarRepuestos() {
        repositorioRepuestos.guardar(new Repuesto("R-001", "Pastillas de freno", 25000, 10));
        // A proposito queda con una sola unidad, para poder probar que una
        // linea aprobada se quede pendiente por pedir.
        repositorioRepuestos.guardar(new Repuesto("R-002", "Banda de freno", 30000, 1));
    }

    // Una orden ya cotizada, lista para que el asesor registre la respuesta
    // del cliente.
    private void cargarOrdenCotizada() {
        Cliente cliente = new Cliente("1144", "Ana Marin", "3001112233", "Cra 5 # 10-20",
                TipoCliente.PARTICULAR, null, null, LocalDate.now().minusMonths(6));
        cliente.registrarAutorizacionTratamientoDatos();
        Motocicleta moto = new Motocicleta("ABC12D", "Bajaj", "Pulsar NS", 200, "Rojo",
                "MOT-9001", "CHA-9001");
        cliente.agregarMotocicleta(moto);
        repositorioClientes.guardar(cliente);

        OrdenDeTrabajo orden = new OrdenDeTrabajo(1001, LocalDate.now(), cliente, moto,
                "Revision de frenos", 23400, NivelCombustible.MEDIO, "Casco y baul",
                false, Sede.SUR, "A3");

        Cotizacion cotizacion = new Cotizacion(LocalDate.now(), null);
        cotizacion.agregarLinea(new LineaDeServicio(
                new Servicio("S-001", "Cambio de pastillas", 60000), 1, 60000));
        cotizacion.agregarLinea(new LineaDeRepuesto(
                repositorioRepuestos.buscar("R-001"), 4, 25000, false));
        cotizacion.agregarLinea(new LineaDeRepuesto(
                repositorioRepuestos.buscar("R-002"), 2, 30000, false));
        orden.adjuntarCotizacion(cotizacion);

        repositorioOrdenes.guardar(orden);
    }

    // Una orden abierta lista para elaborar su cotizacion (CU-13).
    private void cargarOrdenAbierta() {
        Cliente cliente = new Cliente("2255", "Carlos Perez", "3104445566", "Calle 10 # 20-30",
                TipoCliente.PARTICULAR, null, null, LocalDate.now().minusMonths(3));
        cliente.registrarAutorizacionTratamientoDatos();
        Motocicleta moto = new Motocicleta("XYZ98E", "Yamaha", "FZ 25", 250, "Negro",
                "MOT-7002", "CHA-7002");
        cliente.agregarMotocicleta(moto);
        repositorioClientes.guardar(cliente);

        OrdenDeTrabajo orden = new OrdenDeTrabajo(1002, LocalDate.now(), cliente, moto,
                "Mantenimiento general", 15200, NivelCombustible.LLENO, "Ninguno",
                true, Sede.SUR, "B1");
        repositorioOrdenes.guardar(orden);
    }
}
