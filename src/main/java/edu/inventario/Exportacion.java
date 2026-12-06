package edu.inventario;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Exportación de inventario. */
public class Exportacion {

    /** Escribe el inventario completo en un CSV y devuelve la cantidad de filas. */
    public static int exportarCsv(String ruta) {
        List<ItemInventario> inventario = new InventarioService().obtenerInventario();
        try (BufferedWriter archivo = Files.newBufferedWriter(Path.of(ruta), StandardCharsets.UTF_8)) {
            archivo.write("id,nombre,cantidad,estado\n");
            for (ItemInventario item : inventario) {
                archivo.write(item.id() + "," + item.nombre() + "," + item.cantidad() + "," + item.estado() + "\n");
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return inventario.size();
    }
}
