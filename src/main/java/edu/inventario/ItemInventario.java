package edu.inventario;

import java.util.LinkedHashMap;
import java.util.Map;

/** Producto con su estado de stock. */
public record ItemInventario(int id, String nombre, int cantidad, String estado) {

    /** Formato de mapa que usaba el módulo legado (se conserva por compatibilidad). */
    public Map<String, Object> comoMapa() {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("id", id);
        mapa.put("nombre", nombre);
        mapa.put("cantidad", cantidad);
        mapa.put("estado", estado);
        return mapa;
    }
}
