import com.sun.source.tree.BinaryTree;
import com.sun.source.tree.CatchTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.ConditionalExpressionTree;
import com.sun.source.tree.DoWhileLoopTree;
import com.sun.source.tree.EnhancedForLoopTree;
import com.sun.source.tree.ForLoopTree;
import com.sun.source.tree.IfTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.WhileLoopTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/**
 * Análisis estático sencillo del código fuente (solo usa el JDK):
 * complejidad ciclomática por método, líneas lógicas, bloques duplicados, SELECT * y literal del umbral.
 * Uso: java tareas/Analisis.java src/main/java      (se omiten Main.java y Seed.java)
 */
public class Analisis {
    static final int VENTANA = 4; // mínimo de líneas consecutivas para considerar duplicado

    static class Cc extends TreeScanner<Void, Void> {
        int puntos = 0;

        @Override public Void visitIf(IfTree t, Void p) { puntos++; return super.visitIf(t, p); }
        @Override public Void visitForLoop(ForLoopTree t, Void p) { puntos++; return super.visitForLoop(t, p); }
        @Override public Void visitEnhancedForLoop(EnhancedForLoopTree t, Void p) { puntos++; return super.visitEnhancedForLoop(t, p); }
        @Override public Void visitWhileLoop(WhileLoopTree t, Void p) { puntos++; return super.visitWhileLoop(t, p); }
        @Override public Void visitDoWhileLoop(DoWhileLoopTree t, Void p) { puntos++; return super.visitDoWhileLoop(t, p); }
        @Override public Void visitCatch(CatchTree t, Void p) { puntos++; return super.visitCatch(t, p); }
        @Override public Void visitConditionalExpression(ConditionalExpressionTree t, Void p) { puntos++; return super.visitConditionalExpression(t, p); }
        @Override public Void visitBinary(BinaryTree t, Void p) {
            if (t.getKind() == Tree.Kind.CONDITIONAL_AND || t.getKind() == Tree.Kind.CONDITIONAL_OR) {
                puntos++;
            }
            return super.visitBinary(t, p);
        }
    }

    static class Metodos extends TreeScanner<Void, Void> {
        final List<Integer> complejidades = new ArrayList<>();
        int obtenerInventario = -1;
        boolean tieneCinco = false;
        int selectAsterisco = 0;
        final String archivo;

        Metodos(String archivo) { this.archivo = archivo; }

        @Override
        public Void visitMethod(MethodTree m, Void p) {
            if (m.getBody() != null && !m.getName().contentEquals("<init>")) {
                Cc cc = new Cc();
                cc.scan(m.getBody(), null);
                int valor = 1 + cc.puntos;
                complejidades.add(valor);
                if (archivo.equals("Inventario.java") && m.getName().contentEquals("obtenerInventario")) {
                    obtenerInventario = valor;
                }
            }
            return super.visitMethod(m, p);
        }

        @Override
        public Void visitLiteral(LiteralTree t, Void p) {
            if (t.getKind() == Tree.Kind.INT_LITERAL && Integer.valueOf(5).equals(t.getValue())) {
                tieneCinco = true;
            }
            if (t.getKind() == Tree.Kind.STRING_LITERAL && String.valueOf(t.getValue()).contains("SELECT *")) {
                selectAsterisco++;
            }
            return super.visitLiteral(t, p);
        }
    }

    /** Líneas "de código": sin comentarios, sin imports/package y sin líneas que solo tienen llaves. */
    static List<String> lineasLogicas(Path archivo) throws Exception {
        List<String> res = new ArrayList<>();
        boolean enBloque = false;
        for (String bruta : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
            String l = bruta;
            StringBuilder sb = new StringBuilder();
            int i = 0;
            while (i < l.length()) {
                if (enBloque) {
                    int fin = l.indexOf("*/", i);
                    if (fin < 0) { i = l.length(); } else { enBloque = false; i = fin + 2; }
                } else if (l.startsWith("/*", i)) {
                    enBloque = true; i += 2;
                } else if (l.startsWith("//", i)) {
                    i = l.length();
                } else {
                    sb.append(l.charAt(i)); i++;
                }
            }
            String t = sb.toString().trim().replaceAll("\\s+", " ");
            if (t.isEmpty() || t.startsWith("import ") || t.startsWith("package ") || t.matches("[{}()\\[\\];,. ]+")) {
                continue;
            }
            res.add(t);
        }
        return res;
    }

    public static void main(String[] args) throws Exception {
        List<Path> archivos;
        try (Stream<Path> s = Files.walk(Path.of(args[0]))) {
            archivos = s.filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> !p.getFileName().toString().equals("Main.java") && !p.getFileName().toString().equals("Seed.java"))
                    .sorted().toList();
        }
        List<Integer> todas = new ArrayList<>();
        int obtener = -1, selects = 0, archivosConCinco = 0;
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
        try (StandardJavaFileManager fm = jc.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            JavacTask tarea = (JavacTask) jc.getTask(null, fm, null, List.of("-proc:none"), null,
                    fm.getJavaFileObjectsFromPaths(archivos));
            for (CompilationUnitTree cu : tarea.parse()) {
                String nombre = Path.of(cu.getSourceFile().getName()).getFileName().toString();
                Metodos m = new Metodos(nombre);
                m.scan(cu, null);
                todas.addAll(m.complejidades);
                if (m.obtenerInventario >= 0) {
                    obtener = m.obtenerInventario;
                }
                selects += m.selectAsterisco;
                if (m.tieneCinco) {
                    archivosConCinco++;
                }
            }
        }
        // líneas lógicas y duplicados
        List<List<String>> porArchivo = new ArrayList<>();
        int lloc = 0;
        for (Path a : archivos) {
            List<String> l = lineasLogicas(a);
            porArchivo.add(l);
            lloc += l.size();
        }
        Map<String, List<int[]>> ventanas = new HashMap<>();
        for (int f = 0; f < porArchivo.size(); f++) {
            List<String> l = porArchivo.get(f);
            for (int i = 0; i + VENTANA <= l.size(); i++) {
                ventanas.computeIfAbsent(String.join("\n", l.subList(i, i + VENTANA)), k -> new ArrayList<>())
                        .add(new int[] {f, i});
            }
        }
        boolean[][] marca = new boolean[porArchivo.size()][];
        for (int f = 0; f < marca.length; f++) {
            marca[f] = new boolean[porArchivo.get(f).size()];
        }
        for (List<int[]> ocurrencias : ventanas.values()) {
            if (ocurrencias.size() > 1) {
                for (int[] o : ocurrencias) {
                    for (int k = 0; k < VENTANA; k++) {
                        marca[o[0]][o[1] + k] = true;
                    }
                }
            }
        }
        int lineasDup = 0, bloques = 0;
        for (boolean[] fila : marca) {
            boolean dentro = false;
            for (boolean b : fila) {
                if (b) {
                    lineasDup++;
                    if (!dentro) { bloques++; }
                }
                dentro = b;
            }
        }
        int total = todas.stream().mapToInt(Integer::intValue).sum();
        System.out.println("cc_total=" + total);
        System.out.println("cc_maximo=" + todas.stream().mapToInt(Integer::intValue).max().orElse(0));
        System.out.println("cc_promedio=" + String.format(Locale.ROOT, "%.2f", todas.isEmpty() ? 0 : (double) total / todas.size()));
        System.out.println("cc_obtener_inventario=" + obtener);
        System.out.println("metodos=" + todas.size());
        System.out.println("lineas_logicas=" + lloc);
        System.out.println("bloques_duplicados=" + bloques);
        System.out.println("lineas_duplicadas=" + lineasDup);
        System.out.println("archivos_con_el_umbral=" + archivosConCinco);
        System.out.println("select_asterisco=" + selects);
    }
}
