package edu.inventario;

import java.util.List;
import java.util.Map;

/** Conexión a la base de datos (imita la interfaz del conector original: query + close). */
public interface Conexion extends AutoCloseable {
    List<Map<String, Object>> query(String sql);

    @Override
    void close();
}
