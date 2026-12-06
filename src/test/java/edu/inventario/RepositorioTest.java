package edu.inventario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RepositorioTest {

    /** Conexión falsa: registra las consultas y si se cerró. */
    static class ConexionFalsa implements Conexion {
        final List<Map<String, Object>> filas;
        final RuntimeException error;
        final List<String> consultas = new ArrayList<>();
        boolean cerrada = false;

        ConexionFalsa(List<Map<String, Object>> filas, RuntimeException error) {
            this.filas = filas;
            this.error = error;
        }

        @Override
        public List<Map<String, Object>> query(String sql) {
            consultas.add(sql);
            if (error != null) {
                throw error;
            }
            return filas;
        }

        @Override
        public void close() {
            cerrada = true;
        }
    }

    @Test
    void pideSoloLasColumnasNecesarias() {
        ConexionFalsa con = new ConexionFalsa(List.of(Map.of("id", 1, "nombre", "Lapiz", "cantidad", 3)), null);
        List<Producto> productos = new ProductoRepositorio(() -> con).listarParaInventario();
        assertEquals(List.of(new Producto(1, "Lapiz", 3)), productos);
        assertEquals(List.of("SELECT id, nombre, cantidad FROM productos"), con.consultas);
        assertFalse(con.consultas.get(0).contains("*"));
    }

    @Test
    void cierraLaConexionAlTerminar() {
        ConexionFalsa con = new ConexionFalsa(List.of(), null);
        new ProductoRepositorio(() -> con).listarParaInventario();
        assertTrue(con.cerrada);
    }

    @Test
    void cierraLaConexionAunqueLaConsultaFalle() {
        ConexionFalsa con = new ConexionFalsa(List.of(), new IllegalStateException("fallo de BD"));
        assertThrows(IllegalStateException.class, () -> new ProductoRepositorio(() -> con).listarParaInventario());
        assertTrue(con.cerrada);
    }
}
