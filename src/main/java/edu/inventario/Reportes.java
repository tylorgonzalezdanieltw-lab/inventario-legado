package edu.inventario;

import java.util.List;
import java.util.stream.Collectors;

public class Reportes {

    public static List<String> reporteBajoStock() {
        return new InventarioService().productosBajoStock().stream()
                .map(p -> p.nombre() + " (" + p.cantidad() + " uds)")
                .collect(Collectors.toList());
    }
}
