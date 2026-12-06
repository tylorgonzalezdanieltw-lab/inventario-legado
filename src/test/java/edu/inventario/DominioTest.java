package edu.inventario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DominioTest {

    @ParameterizedTest
    @CsvSource({"0,Bajo stock", "4,Bajo stock", "5,OK", "6,OK", "100,OK"})
    void clasificaLosValoresLimite(int cantidad, String esperado) {
        assertEquals(esperado, Dominio.clasificarStock(cantidad));
    }

    @Test
    void laReglaDependeSoloDelUmbral() {
        assertTrue(Dominio.esBajoStock(Dominio.UMBRAL_BAJO_STOCK - 1));
        assertFalse(Dominio.esBajoStock(Dominio.UMBRAL_BAJO_STOCK));
    }
}
