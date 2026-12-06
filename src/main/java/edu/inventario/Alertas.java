package edu.inventario;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Alertas {

    public static List<String> generarAlertas() {
        Conexion conexion = Db.conectarDb();
        List<Map<String, Object>> datos = conexion.query("SELECT * FROM productos");
        List<String> lista = new ArrayList<>();
        for (Map<String, Object> d : datos) {
            int cantidad = ((Number) d.get("cantidad")).intValue();
            if (Dominio.esBajoStock(cantidad)) {
                lista.add("ALERTA: " + d.get("nombre") + " tiene solo " + d.get("cantidad") + " unidades");
            }
        }
        return lista;
    }
}
