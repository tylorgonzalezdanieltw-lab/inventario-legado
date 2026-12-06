package edu.inventario;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/** Base de datos temporal para las pruebas (no toca data/inventario.db). */
abstract class BaseConBd {
    protected Path carpeta;
    protected String rutaBd;

    protected List<Map.Entry<String, Integer>> productos() {
        return List.of(Map.entry("Lapiz", 0), Map.entry("Cuaderno", 4), Map.entry("Borrador", 5), Map.entry("Regla", 100));
    }

    @BeforeEach
    void crearBd() throws IOException {
        carpeta = Files.createTempDirectory("inventario-test");
        rutaBd = Seed.crearBd(carpeta.resolve("prueba.db").toString(), productos());
        System.setProperty("inventario.db", rutaBd);
    }

    @AfterEach
    void limpiar() {
        System.clearProperty("inventario.db");
        try (Stream<Path> s = Files.walk(carpeta)) {
            s.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        } catch (IOException ignorada) {
            // en Windows puede haber archivos en uso; no importa para la prueba
        }
    }
}
