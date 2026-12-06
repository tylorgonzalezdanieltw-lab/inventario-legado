package edu.inventario;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Fachada de compatibilidad: conserva la función pública obtenerInventario() del módulo legado. */
public class Inventario {

    public static List<Map<String, Object>> obtenerInventario() {
        return new InventarioService().obtenerInventario().stream()
                .map(ItemInventario::comoMapa)
                .collect(Collectors.toList());
    }
}
