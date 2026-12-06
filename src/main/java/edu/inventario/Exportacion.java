package edu.inventario;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Exportacion {

    public static int exportarCsv(String ruta) {
        Conexion conexion = Db.conectarDb();
        List<Map<String, Object>> datos = conexion.query("SELECT * FROM productos");
        List<String> lista = new ArrayList<>();
        for (Map<String, Object> d : datos) {
            int cantidad = ((Number) d.get("cantidad")).intValue();
            String estado;
            if (cantidad < 5) {
                estado = "Bajo stock";
            } else {
                estado = "OK";
            }
            lista.add(d.get("id") + "," + d.get("nombre") + "," + d.get("cantidad") + "," + estado);
        }
        try (BufferedWriter archivo = Files.newBufferedWriter(Path.of(ruta), StandardCharsets.UTF_8)) {
            archivo.write("id,nombre,cantidad,estado\n");
            for (String linea : lista) {
                archivo.write(linea + "\n");
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return lista.size();
    }
}
