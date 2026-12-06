import edu.inventario.Alertas;
import edu.inventario.Db;
import edu.inventario.Exportacion;
import edu.inventario.Inventario;
import edu.inventario.Reportes;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Mide el tiempo de respuesta de obtenerInventario() y las conexiones que quedan abiertas. */
public class Benchmark {
    public static void main(String[] args) throws Exception {
        if (!Files.exists(Path.of(Db.rutaBd()))) {
            System.err.println("No existe la base de datos " + Db.rutaBd() + ". Ejecuta: java tareas/Tareas.java sembrar");
            System.exit(2);
        }
        // 1) Fugas: usamos una vez cada punto de entrada y vemos cuántas conexiones quedaron abiertas.
        Inventario.obtenerInventario();
        Reportes.reporteBajoStock();
        Alertas.generarAlertas();
        Path csv = Files.createTempFile("inventario", ".csv");
        Exportacion.exportarCsv(csv.toString());
        Files.deleteIfExists(csv);
        int abiertas = Db.conexionesAbiertas();

        // 2) Tiempo: calentamiento y mediana de 15 ejecuciones.
        for (int i = 0; i < 3; i++) {
            Inventario.obtenerInventario();
        }
        List<Double> tiempos = new ArrayList<>();
        int filas = 0;
        for (int i = 0; i < 15; i++) {
            long inicio = System.nanoTime();
            filas = Inventario.obtenerInventario().size();
            tiempos.add((System.nanoTime() - inicio) / 1_000_000.0);
        }
        Collections.sort(tiempos);
        System.out.println("mediana_ms=" + String.format(java.util.Locale.ROOT, "%.1f", tiempos.get(tiempos.size() / 2)));
        System.out.println("filas=" + filas);
        System.out.println("conexiones_sin_cerrar=" + abiertas);
    }
}
