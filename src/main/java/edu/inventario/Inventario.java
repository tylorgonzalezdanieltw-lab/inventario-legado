package edu.inventario;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Inventario {

    public static List<Map<String, Object>> obtenerInventario() {
        List<Producto> productos = new ProductoRepositorio().listarParaInventario();
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Producto p : productos) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", p.id());
            item.put("nombre", p.nombre());
            item.put("cantidad", p.cantidad());
            item.put("estado", Dominio.clasificarStock(p.cantidad()));
            lista.add(item);
        }
        return lista;
    }
}
