package edu.inventario;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Lee productos pidiendo solo las columnas necesarias y cerrando siempre la conexión. */
public class ProductoRepositorio {
    static final String COLUMNAS_INVENTARIO = "id, nombre, cantidad";

    private final Supplier<Conexion> fabricaConexion;

    public ProductoRepositorio() {
        this(Db::conectarDb);
    }

    public ProductoRepositorio(Supplier<Conexion> fabricaConexion) {
        this.fabricaConexion = fabricaConexion;
    }

    /** Devuelve id, nombre y cantidad de todos los productos. */
    public List<Producto> listarParaInventario() {
        try (Conexion conexion = fabricaConexion.get()) {
            return conexion.query("SELECT " + COLUMNAS_INVENTARIO + " FROM productos").stream()
                    .map(ProductoRepositorio::aProducto)
                    .toList();
        }
    }

    private static Producto aProducto(Map<String, Object> fila) {
        return new Producto(((Number) fila.get("id")).intValue(), (String) fila.get("nombre"),
                ((Number) fila.get("cantidad")).intValue());
    }
}
