package edu.inventario;

import java.util.List;
import java.util.stream.Collectors;

/** Reportes de inventario. */
public class Reportes {

    /** Lista "nombre (N uds)" de cada producto con bajo stock. */
    public static List<String> reporteBajoStock() {
        return new InventarioService().productosBajoStock().stream()
                .map(p -> p.nombre() + " (" + p.cantidad() + " uds)")
                .collect(Collectors.toList());
    }
}
