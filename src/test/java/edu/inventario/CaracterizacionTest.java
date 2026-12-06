package edu.inventario;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de caracterización: fijan el comportamiento ACTUAL del módulo legado.
 * Se escriben antes de refactorizar; si después siguen en verde, el comportamiento externo no cambió.
 */
class CaracterizacionTest extends BaseConBd {

    @Test
    void inventarioDevuelveIdNombreCantidadYEstado() {
        assertEquals(List.of(
                Map.of("id", 1, "nombre", "Lapiz", "cantidad", 0, "estado", "Bajo stock"),
                Map.of("id", 2, "nombre", "Cuaderno", "cantidad", 4, "estado", "Bajo stock"),
                Map.of("id", 3, "nombre", "Borrador", "cantidad", 5, "estado", "OK"),
                Map.of("id", 4, "nombre", "Regla", "cantidad", 100, "estado", "OK")),
                Inventario.obtenerInventario());
    }

    @Test
    void elLimiteEsEstrictamenteMenorQueCinco() {
        Map<Object, Object> estados = new java.util.HashMap<>();
        Inventario.obtenerInventario().forEach(p -> estados.put(p.get("cantidad"), p.get("estado")));
        assertEquals("Bajo stock", estados.get(4));
        assertEquals("OK", estados.get(5));
    }

    @Test
    void elReporteListaSoloProductosConBajoStock() {
        assertEquals(List.of("Lapiz (0 uds)", "Cuaderno (4 uds)"), Reportes.reporteBajoStock());
    }

    @Test
    void lasAlertasTienenElFormatoEsperado() {
        assertEquals(List.of("ALERTA: Lapiz tiene solo 0 unidades", "ALERTA: Cuaderno tiene solo 4 unidades"),
                Alertas.generarAlertas());
    }

    @Test
    void laExportacionCsvEscribeTodosLosProductos() throws IOException {
        Path csv = carpeta.resolve("salida.csv");
        assertEquals(4, Exportacion.exportarCsv(csv.toString()));
        assertEquals(List.of("id,nombre,cantidad,estado", "1,Lapiz,0,Bajo stock", "2,Cuaderno,4,Bajo stock",
                "3,Borrador,5,OK", "4,Regla,100,OK"), Files.readAllLines(csv));
    }
}
