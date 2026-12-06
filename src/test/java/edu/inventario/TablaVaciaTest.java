package edu.inventario;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TablaVaciaTest extends BaseConBd {
    @Override
    protected List<Map.Entry<String, Integer>> productos() {
        return List.of();
    }

    @Test
    void conTablaVaciaTodoDevuelveVacio() {
        assertEquals(List.of(), Inventario.obtenerInventario());
        assertEquals(List.of(), Reportes.reporteBajoStock());
        assertEquals(List.of(), Alertas.generarAlertas());
    }
}
