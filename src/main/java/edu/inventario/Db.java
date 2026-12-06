package edu.inventario;

import java.util.concurrent.atomic.AtomicInteger;

/** Punto de acceso a la base de datos (simulada con SQLite). */
public final class Db {
    private static final AtomicInteger ABIERTAS = new AtomicInteger();

    private Db() {
    }

    public static String rutaBd() {
        return System.getProperty("inventario.db", System.getenv().getOrDefault("INVENTARIO_DB", "data/inventario.db"));
    }

    public static Conexion conectarDb() {
        return new ConexionSqlite(rutaBd());
    }

    /** Cantidad de conexiones abiertas que nadie ha cerrado (sirve para detectar fugas). */
    public static int conexionesAbiertas() {
        return ABIERTAS.get();
    }

    static void alAbrir() {
        ABIERTAS.incrementAndGet();
    }

    static void alCerrar() {
        ABIERTAS.decrementAndGet();
    }
}
