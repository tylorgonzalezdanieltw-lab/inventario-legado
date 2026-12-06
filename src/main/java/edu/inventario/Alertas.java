package edu.inventario;

import java.util.List;
import java.util.stream.Collectors;

/** Alertas de inventario. */
public class Alertas {

    /** Genera un mensaje de alerta por cada producto con bajo stock. */
    public static List<String> generarAlertas() {
        return new InventarioService().productosBajoStock().stream()
                .map(p -> "ALERTA: " + p.nombre() + " tiene solo " + p.cantidad() + " unidades")
                .collect(Collectors.toList());
    }
}
