package edu.inventario;

import java.util.List;
import java.util.stream.Collectors;

public class Alertas {

    public static List<String> generarAlertas() {
        return new InventarioService().productosBajoStock().stream()
                .map(p -> "ALERTA: " + p.nombre() + " tiene solo " + p.cantidad() + " unidades")
                .collect(Collectors.toList());
    }
}
