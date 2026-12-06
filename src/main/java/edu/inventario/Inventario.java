package edu.inventario;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Inventario {

    public static List<Map<String, Object>> obtenerInventario() {
        Conexion conexion = Db.conectarDb();
        List<Map<String, Object>> datos = conexion.query("SELECT * FROM productos");
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Map<String, Object> d : datos) {
            int cantidad = ((Number) d.get("cantidad")).intValue();
            String alerta;
            if (cantidad < 5) {
                alerta = "Bajo stock";
            } else {
                alerta = "OK";
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", d.get("id"));
            item.put("nombre", d.get("nombre"));
            item.put("cantidad", d.get("cantidad"));
            item.put("estado", alerta);
            lista.add(item);
        }
        return lista;
    }
}
