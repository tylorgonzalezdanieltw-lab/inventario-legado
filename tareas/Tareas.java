import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * Tareas del proyecto (solo necesita el JDK). Se ejecuta desde la carpeta raíz del proyecto:
 *
 *   java tareas/Tareas.java descargar            baja las librerías a lib/ (una sola vez)
 *   java tareas/Tareas.java sembrar              crea data/inventario.db (50.000 productos)
 *   java tareas/Tareas.java ejecutar             muestra el inventario y las alertas
 *   java tareas/Tareas.java probar               compila y ejecuta las pruebas JUnit
 *   java tareas/Tareas.java cobertura            pruebas + cobertura de líneas (JaCoCo)
 *   java tareas/Tareas.java medir antes|despues  guarda las métricas en metricas_<etiqueta>.json
 *   java tareas/Tareas.java comparar [tiempos.json]   tabla comparativa antes/después
 */
public class Tareas {
    static final Path RAIZ = Path.of("").toAbsolutePath();
    static final Path LIB = RAIZ.resolve("lib");
    static final Path TARGET = RAIZ.resolve("target");
    static final String BASE = "https://repo1.maven.org/maven2/";
    static final String SQLITE = "sqlite-jdbc-3.44.1.0.jar";
    static final String SLF4J = "slf4j-api-1.7.36.jar";
    static final String JUNIT = "junit-platform-console-standalone-1.10.1.jar";
    static final String AGENTE = "org.jacoco.agent-0.8.11-runtime.jar";
    static final String CLI = "org.jacoco.cli-0.8.11-nodeps.jar";

    public static void main(String[] args) throws Exception {
        if (Runtime.version().feature() < 17) {
            fallar("Se necesita JDK 17 o superior (tienes la versión " + Runtime.version().feature() + ").");
        }
        if (!Files.isDirectory(RAIZ.resolve("src/main/java"))) {
            fallar("Ejecuta este comando desde la carpeta raíz del proyecto (la que contiene src/ y tareas/).");
        }
        String cmd = args.length > 0 ? args[0] : "ayuda";
        switch (cmd) {
            case "descargar" -> descargar();
            case "sembrar" -> { compilarPrincipal(); correrClase("edu.inventario.Seed", List.of()); }
            case "ejecutar" -> { compilarPrincipal(); correrClase("edu.inventario.Main", List.of()); }
            case "probar" -> probar(false, false);
            case "cobertura" -> probar(true, false);
            case "medir" -> medir(args.length > 1 ? args[1] : "");
            case "comparar" -> comparar(args.length > 1 ? args[1] : null);
            default -> ayuda();
        }
    }

    static void ayuda() {
        System.out.println("""
                Comandos (se ejecutan desde la carpeta raíz del proyecto):
                  java tareas/Tareas.java descargar              baja las librerías a lib/ (una sola vez)
                  java tareas/Tareas.java sembrar                crea data/inventario.db (50.000 productos)
                  java tareas/Tareas.java ejecutar               muestra el inventario y las alertas
                  java tareas/Tareas.java probar                 compila y ejecuta las pruebas JUnit
                  java tareas/Tareas.java cobertura              pruebas + cobertura de líneas (JaCoCo)
                  java tareas/Tareas.java medir antes|despues    guarda las métricas en metricas_<etiqueta>.json
                  java tareas/Tareas.java comparar [tiempos.json]  tabla comparativa antes/después
                """);
    }

    // ---------------------------------------------------------------- descargar

    static void descargar() throws IOException {
        Files.createDirectories(LIB);
        Map<String, String> jars = new LinkedHashMap<>();
        jars.put(SQLITE, BASE + "org/xerial/sqlite-jdbc/3.44.1.0/" + SQLITE);
        jars.put(SLF4J, BASE + "org/slf4j/slf4j-api/1.7.36/" + SLF4J);
        jars.put(JUNIT, BASE + "org/junit/platform/junit-platform-console-standalone/1.10.1/" + JUNIT);
        jars.put(AGENTE, BASE + "org/jacoco/org.jacoco.agent/0.8.11/" + AGENTE);
        jars.put(CLI, BASE + "org/jacoco/org.jacoco.cli/0.8.11/" + CLI);
        for (Map.Entry<String, String> jar : jars.entrySet()) {
            Path destino = LIB.resolve(jar.getKey());
            if (Files.exists(destino)) {
                System.out.println("ya existe  " + jar.getKey());
                continue;
            }
            System.out.print("descargando " + jar.getKey() + " ... ");
            try (InputStream in = URI.create(jar.getValue()).toURL().openStream()) {
                Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("ok (" + Files.size(destino) / 1024 + " KB)");
            } catch (IOException e) {
                System.out.println("ERROR");
                fallar("No se pudo descargar " + jar.getValue() + "\n  " + e
                        + "\n  Descárgalo a mano desde esa dirección y guárdalo en la carpeta lib/.");
            }
        }
        System.out.println("Listo: las librerías están en " + LIB);
    }

    // ---------------------------------------------------------------- compilar

    static String classpath(boolean conPruebas) {
        List<String> partes = new ArrayList<>();
        partes.add(TARGET.resolve("classes").toString());
        if (conPruebas) {
            partes.add(TARGET.resolve("test-classes").toString());
            partes.add(LIB.resolve(JUNIT).toString());
        }
        partes.add(LIB.resolve(SQLITE).toString());
        partes.add(LIB.resolve(SLF4J).toString());
        return String.join(java.io.File.pathSeparator, partes);
    }

    static void exigirLibs(String... nombres) {
        for (String n : nombres) {
            if (!Files.exists(LIB.resolve(n))) {
                fallar("Falta lib/" + n + ". Ejecuta primero:  java tareas/Tareas.java descargar");
            }
        }
    }

    static void compilar(Path fuentes, Path salida, String cp) throws IOException {
        List<String> args = new ArrayList<>(List.of("-d", salida.toString(), "-cp", cp, "-encoding", "UTF-8", "--release", "17",
                "-Xlint:none"));
        try (Stream<Path> s = Files.walk(fuentes)) {
            s.filter(p -> p.toString().endsWith(".java")).forEach(p -> args.add(p.toString()));
        }
        Files.createDirectories(salida);
        JavaCompiler compilador = ToolProvider.getSystemJavaCompiler();
        if (compilador == null) {
            fallar("Este Java no incluye el compilador: instala un JDK (no solo el JRE).");
        }
        if (compilador.run(null, null, null, args.toArray(new String[0])) != 0) {
            fallar("Error de compilación en " + fuentes);
        }
    }

    static void compilarPrincipal() throws IOException {
        exigirLibs(SQLITE, SLF4J);
        compilar(RAIZ.resolve("src/main/java"), TARGET.resolve("classes"), classpath(false));
    }

    // ---------------------------------------------------------------- ejecutar procesos

    static String java() {
        boolean win = System.getProperty("os.name").toLowerCase().contains("win");
        return Path.of(System.getProperty("java.home"), "bin", win ? "java.exe" : "java").toString();
    }

    record Resultado(int codigo, String salida, String errores) {}

    /** Ejecuta java con los argumentos dados. Si eco es true, muestra la salida mientras se produce. */
    static Resultado correr(List<String> argumentos, boolean eco) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add(java());
        cmd.add("-Dstdout.encoding=UTF-8"); // para leer bien las tildes de los procesos hijos
        cmd.add("-Dfile.encoding=UTF-8");
        cmd.addAll(argumentos);
        Process p = new ProcessBuilder(cmd).directory(RAIZ.toFile()).start();
        StringBuilder err = new StringBuilder();
        Thread t = new Thread(() -> {
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getErrorStream(), StandardCharsets.UTF_8))) {
                r.lines().forEach(l -> err.append(l).append('\n'));
            } catch (IOException ignorada) {
                // sin acción
            }
        });
        t.start();
        StringBuilder out = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = r.readLine()) != null) {
                out.append(linea).append('\n');
                if (eco) {
                    System.out.println(linea);
                }
            }
        }
        int codigo = p.waitFor();
        t.join();
        return new Resultado(codigo, out.toString(), err.toString());
    }

    static void correrClase(String clase, List<String> extra) throws Exception {
        List<String> a = new ArrayList<>(List.of("-cp", classpath(false), clase));
        a.addAll(extra);
        Resultado r = correr(a, true);
        if (r.codigo() != 0) {
            System.err.println(r.errores());
            fallar("La ejecución de " + clase + " terminó con error.");
        }
    }

    // ---------------------------------------------------------------- pruebas y cobertura

    record Pruebas(int total, int exitosas, double cobertura) {}

    static Pruebas probar(boolean cobertura, boolean silencioso) throws Exception {
        compilarPrincipal();
        if (!Files.isDirectory(RAIZ.resolve("src/test/java"))) {
            System.out.println("No hay pruebas automatizadas (no existe src/test/java): 0 pruebas, 0 % de cobertura.");
            return new Pruebas(0, 0, 0);
        }
        exigirLibs(JUNIT);
        compilar(RAIZ.resolve("src/test/java"), TARGET.resolve("test-classes"), classpath(true));
        Path exec = TARGET.resolve("jacoco.exec");
        Files.deleteIfExists(exec);
        List<String> a = new ArrayList<>();
        if (cobertura) {
            exigirLibs(AGENTE, CLI);
            a.add("-javaagent:" + LIB.resolve(AGENTE) + "=destfile=" + exec + ",includes=edu.inventario.*");
        }
        a.addAll(List.of("-jar", LIB.resolve(JUNIT).toString(), "execute", "--disable-banner", "--disable-ansi-colors",
                "--details=tree", "--class-path", classpath(true), "--scan-class-path",
                TARGET.resolve("test-classes").toString()));
        Resultado r = correr(a, !silencioso);
        int total = contar(r.salida(), "tests found");
        int exitosas = contar(r.salida(), "tests successful");
        double pct = 0;
        if (cobertura) {
            Path csv = TARGET.resolve("jacoco.csv");
            Resultado c = correr(List.of("-jar", LIB.resolve(CLI).toString(), "report", exec.toString(), "--classfiles",
                    TARGET.resolve("classes").toString(), "--csv", csv.toString()), false);
            if (c.codigo() != 0 || !Files.exists(csv)) {
                fallar("No se pudo generar el reporte de cobertura:\n" + c.errores() + c.salida());
            }
            pct = coberturaDeLineas(csv);
            System.out.printf("%nCobertura de líneas (sin Main ni Seed): %.1f %%   (detalle en target/jacoco.csv)%n", pct);
        }
        return new Pruebas(total, exitosas, pct);
    }

    static int contar(String texto, String etiqueta) {
        Matcher m = Pattern.compile("(\\d+) " + Pattern.quote(etiqueta)).matcher(texto);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    static double coberturaDeLineas(Path csv) throws IOException {
        long perdidas = 0, cubiertas = 0;
        List<String> lineas = Files.readAllLines(csv);
        for (String linea : lineas.subList(1, lineas.size())) {
            String[] c = linea.split(",");
            if (c[2].equals("Main") || c[2].equals("Seed")) {
                continue;
            }
            perdidas += Long.parseLong(c[7]);
            cubiertas += Long.parseLong(c[8]);
        }
        return perdidas + cubiertas == 0 ? 0 : 100.0 * cubiertas / (perdidas + cubiertas);
    }

    // ---------------------------------------------------------------- medir

    static Map<String, String> clavesValor(String texto) {
        Map<String, String> m = new LinkedHashMap<>();
        for (String l : texto.split("\n")) {
            int i = l.indexOf('=');
            if (i > 0 && l.substring(0, i).matches("[a-z_]+")) {
                m.put(l.substring(0, i), l.substring(i + 1).trim());
            }
        }
        return m;
    }

    static void medir(String etiqueta) throws Exception {
        if (!etiqueta.equals("antes") && !etiqueta.equals("despues")) {
            fallar("Uso: java tareas/Tareas.java medir antes|despues");
        }
        compilarPrincipal();
        System.out.println("Midiendo (puede tardar unos segundos)...");
        Map<String, String> r = new LinkedHashMap<>();
        Resultado b = correr(List.of("-cp", classpath(false), "tareas/Benchmark.java"), false);
        if (b.codigo() != 0) {
            fallar("No se pudo medir el tiempo:\n" + b.errores());
        }
        r.putAll(clavesValor(b.salida()));
        Resultado a = correr(List.of("tareas/Analisis.java", "src/main/java"), false);
        if (a.codigo() != 0) {
            fallar("No se pudo analizar el código:\n" + a.errores());
        }
        r.putAll(clavesValor(a.salida()));
        Pruebas p = probar(true, true);
        r.put("pruebas", String.valueOf(p.total()));
        r.put("pruebas_ok", String.valueOf(p.exitosas()));
        r.put("cobertura_pct", String.format(java.util.Locale.ROOT, "%.1f", p.cobertura()));
        StringBuilder json = new StringBuilder("{\n  \"etiqueta\": \"" + etiqueta + "\"");
        r.forEach((k, v) -> json.append(",\n  \"").append(k).append("\": ").append(v));
        json.append("\n}\n");
        Path destino = RAIZ.resolve("metricas_" + etiqueta + ".json");
        Files.writeString(destino, json.toString());
        System.out.println(json + "Guardado en " + destino.getFileName());
    }

    // ---------------------------------------------------------------- comparar

    static Map<String, Double> leerJson(Path p) throws IOException {
        if (!Files.exists(p)) {
            fallar("Falta " + p.getFileName() + ". Ejecuta: java tareas/Tareas.java medir "
                    + p.getFileName().toString().replace("metricas_", "").replace(".json", ""));
        }
        Map<String, Double> m = new LinkedHashMap<>();
        Matcher mm = Pattern.compile("\"(\\w+)\"\\s*:\\s*(-?[0-9.]+)").matcher(Files.readString(p));
        while (mm.find()) {
            m.put(mm.group(1), Double.parseDouble(mm.group(2)));
        }
        return m;
    }

    static String num(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(java.util.Locale.ROOT, "%.2f", v);
    }

    static String variacion(double a, double d, boolean menorEsMejor) {
        if (a == d) {
            return "sin cambio";
        }
        if (a == 0) {
            return "+" + num(d);
        }
        double pct = (d - a) / a * 100;
        boolean mejora = (pct < 0) == menorEsMejor;
        return String.format(java.util.Locale.ROOT, "%+.0f %% (%s)", pct, mejora ? "mejora" : "empeora");
    }

    static void fila(String nombre, double a, double d, String unidad, boolean menorEsMejor) {
        System.out.println("| " + nombre + " | " + num(a) + unidad + " | " + num(d) + unidad + " | "
                + variacion(a, d, menorEsMejor) + " |");
    }

    static long minutos(String a, String b) {
        String[] x = a.split(":"), y = b.split(":");
        return (Long.parseLong(y[0]) * 60 + Long.parseLong(y[1])) - (Long.parseLong(x[0]) * 60 + Long.parseLong(x[1]));
    }

    static void comparar(String tiempos) throws IOException {
        Map<String, Double> a = leerJson(RAIZ.resolve("metricas_antes.json"));
        Map<String, Double> d = leerJson(RAIZ.resolve("metricas_despues.json"));
        System.out.println("| Indicador | Antes (main) | Después (refactor) | Variación |");
        System.out.println("|---|---|---|---|");
        fila("Tiempo de respuesta de obtenerInventario (50.000 productos)", a.get("mediana_ms"), d.get("mediana_ms"), " ms", true);
        fila("Complejidad ciclomática de obtenerInventario", a.get("cc_obtener_inventario"), d.get("cc_obtener_inventario"), "", true);
        fila("Complejidad máxima de un método", a.get("cc_maximo"), d.get("cc_maximo"), "", true);
        fila("Complejidad promedio por método", a.get("cc_promedio"), d.get("cc_promedio"), "", true);
        fila("Bloques de código duplicado (≥ 4 líneas)", a.get("bloques_duplicados"), d.get("bloques_duplicados"), "", true);
        fila("Líneas duplicadas", a.get("lineas_duplicadas"), d.get("lineas_duplicadas"), "", true);
        fila("Archivos donde está escrita la regla del umbral", a.get("archivos_con_el_umbral"), d.get("archivos_con_el_umbral"), "", true);
        fila("Consultas con SELECT *", a.get("select_asterisco"), d.get("select_asterisco"), "", true);
        fila("Conexiones a BD sin cerrar (tras usar los 4 puntos de entrada)", a.get("conexiones_sin_cerrar"), d.get("conexiones_sin_cerrar"), "", true);
        fila("Pruebas automatizadas", a.get("pruebas"), d.get("pruebas"), "", false);
        fila("Cobertura de pruebas (líneas)", a.get("cobertura_pct"), d.get("cobertura_pct"), " %", false);
        if (tiempos != null) {
            Map<String, String> t = new LinkedHashMap<>();
            Matcher m = Pattern.compile("\"(\\w+)\"\\s*:\\s*\"(\\d{1,2}:\\d{2})\"").matcher(Files.readString(Path.of(tiempos)));
            while (m.find()) {
                t.put(m.group(1), m.group(2));
            }
            long lead = minutos(t.get("issue_creado"), t.get("merge_a_main"));
            long mttr = minutos(t.get("analisis_inicio"), t.get("analisis_fin"))
                    + minutos(t.get("implementacion_inicio"), t.get("implementacion_fin"))
                    + minutos(t.get("pruebas_inicio"), t.get("pruebas_fin"));
            System.out.println("| Lead time (issue → merge en main) | n/a | " + lead + " min | métrica de proceso |");
            System.out.println("| MTTR (análisis + implementación + prueba) | n/a | " + mttr + " min | métrica de proceso |");
        }
    }

    static void fallar(String mensaje) {
        System.err.println("\nERROR: " + mensaje);
        System.exit(1);
    }
}
