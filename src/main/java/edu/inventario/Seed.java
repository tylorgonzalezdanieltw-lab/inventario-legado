package edu.inventario;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Crea la base de datos de ejemplo (SQLite). Uso: java tareas/Tareas.java sembrar */
public final class Seed {
    private Seed() {
    }

    /** Crea la BD con las filas indicadas (nombre -> cantidad); el resto de columnas se rellena. */
    public static String crearBd(String ruta, List<Map.Entry<String, Integer>> filas) {
        File archivo = new File(ruta);
        if (archivo.getParentFile() != null) {
            archivo.getParentFile().mkdirs();
        }
        archivo.delete();
        Random rng = new Random(42);
        String[] categorias = {"Papelería", "Aseo", "Tecnología", "Mobiliario"};
        try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + ruta)) {
            try (Statement st = con.createStatement()) {
                st.execute("CREATE TABLE productos (id INTEGER PRIMARY KEY, nombre TEXT NOT NULL, descripcion TEXT, "
                        + "categoria TEXT, proveedor TEXT, precio REAL, cantidad INTEGER NOT NULL, ubicacion TEXT, "
                        + "notas TEXT, fecha_ingreso TEXT)");
            }
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO productos (nombre, descripcion, categoria, "
                    + "proveedor, precio, cantidad, ubicacion, notas, fecha_ingreso) VALUES (?,?,?,?,?,?,?,?,?)")) {
                for (Map.Entry<String, Integer> fila : filas) {
                    ps.setString(1, fila.getKey());
                    ps.setString(2, "Descripción extensa del producto " + fila.getKey() + ". "
                            + "Material resistente, uso institucional. ".repeat(6));
                    ps.setString(3, categorias[rng.nextInt(categorias.length)]);
                    ps.setString(4, "Proveedor " + (1 + rng.nextInt(40)));
                    ps.setDouble(5, Math.round((1000 + rng.nextDouble() * 899000) * 100) / 100.0);
                    ps.setInt(6, fila.getValue());
                    ps.setString(7, "Bodega " + "ABCD".charAt(rng.nextInt(4)) + "-" + (1 + rng.nextInt(30)));
                    ps.setString(8, "Notas internas de inventario: revisar rotación y condiciones de almacenamiento. "
                            .repeat(2));
                    ps.setString(9, String.format("2018-%02d-%02d", 1 + rng.nextInt(12), 1 + rng.nextInt(28)));
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        return ruta;
    }

    public static void main(String[] args) {
        int total = Integer.parseInt(System.getProperty("seed.filas", "50000"));
        Random rng = new Random(7);
        List<Map.Entry<String, Integer>> filas = new ArrayList<>();
        for (int i = 1; i <= total; i++) {
            filas.add(Map.entry(String.format("Producto %05d", i), rng.nextInt(61)));
        }
        String ruta = crearBd(Db.rutaBd(), filas);
        System.out.println("Base creada en " + ruta + " con " + total + " productos");
    }
}
