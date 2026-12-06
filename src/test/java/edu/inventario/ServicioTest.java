package edu.inventario;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** El servicio se prueba sin base de datos: basta una conexión falsa. */
class ServicioTest {

    private static InventarioService servicioCon(List<Map<String, Object>> filas) {
        Conexion falsa = new Conexion() {
            @Override
            public List<Map<String, Object>> query(String sql) {
                return filas;
            }

            @Override
            public void close() {
            }
        };
        return new InventarioService(new ProductoRepositorio(() -> falsa));
    }

    private static final List<Map<String, Object>> FILAS = List.of(
            Map.of("id", 1, "nombre", "Lapiz", "cantidad", 0),
            Map.of("id", 2, "nombre", "Borrador", "cantidad", 5));

    @Test
    void obtenerInventarioAgregaElEstado() {
        assertEquals(List.of(new ItemInventario(1, "Lapiz", 0, "Bajo stock"), new ItemInventario(2, "Borrador", 5, "OK")),
                servicioCon(FILAS).obtenerInventario());
    }

    @Test
    void productosBajoStockFiltraPorUmbral() {
        assertEquals(List.of(new Producto(1, "Lapiz", 0)), servicioCon(FILAS).productosBajoStock());
    }

    @Test
    void sinProductosDevuelveListasVacias() {
        InventarioService servicio = servicioCon(List.of());
        assertEquals(List.of(), servicio.obtenerInventario());
        assertEquals(List.of(), servicio.productosBajoStock());
    }
}
