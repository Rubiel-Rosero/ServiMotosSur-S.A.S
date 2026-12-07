package servimotos.Reportes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import servimotos.ordenes.modelo.OrdenDeTrabajo;

public class VistaReportes {
    private ControladorReportes controlador;
    private Scanner teclado;

    public VistaReportes(ControladorReportes controlador, Scanner teclado) {
        this.controlador = controlador;
        this.teclado = teclado;
    }

    public void mostrarReporte() {
        try {
            System.out.print("Documento de la flota: ");
            String documento = teclado.nextLine().trim();
            System.out.print("Desde (AAAA-MM-DD): ");
            LocalDate desde = LocalDate.parse(teclado.nextLine().trim());
            System.out.print("Hasta (AAAA-MM-DD): ");
            LocalDate hasta = LocalDate.parse(teclado.nextLine().trim());

            Map<String, List<OrdenDeTrabajo>> reporte = controlador.generarReporte(documento, desde, hasta);

            System.out.println("\n--- REPORTE CU-55 ---");
            for (String placa : reporte.keySet()) {
                System.out.println("Placa: " + placa + " - " + reporte.get(placa).size() + " ordenes terminadas");
                for (OrdenDeTrabajo o : reporte.get(placa)) {
                    System.out.println(
                            "  - OT-" + o.getNumero() + " | " + o.getFechaTerminacion() + " | " + o.getEstado());
                }

                if (reporte.isEmpty()) {
                    System.out.println("Sin resultados.");
                }
            }
        }

        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
