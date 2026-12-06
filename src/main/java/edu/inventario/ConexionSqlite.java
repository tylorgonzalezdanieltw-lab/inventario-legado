package edu.inventario;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class ConexionSqlite implements Conexion {
    private final Connection con;
    private boolean cerrada = false;

    ConexionSqlite(String ruta) {
        try {
            con = DriverManager.getConnection("jdbc:sqlite:" + ruta);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo abrir la base de datos: " + ruta, e);
        }
        Db.alAbrir();
    }

    @Override
    public List<Map<String, Object>> query(String sql) {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int columnas = meta.getColumnCount();
            String[] nombres = new String[columnas];
            for (int i = 0; i < columnas; i++) {
                nombres[i] = meta.getColumnLabel(i + 1);
            }
            List<Map<String, Object>> filas = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();
                for (int i = 0; i < columnas; i++) {
                    fila.put(nombres[i], rs.getObject(i + 1));
                }
                filas.add(fila);
            }
            return filas;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al consultar: " + sql, e);
        }
    }

    @Override
    public void close() {
        if (cerrada) {
            return;
        }
        cerrada = true;
        try {
            con.close();
        } catch (SQLException ignorada) {
            // sin acción
        }
        Db.alCerrar();
    }
}
