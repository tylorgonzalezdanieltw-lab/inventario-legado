package edu.inventario;

/** Reglas de negocio del inventario (sin acceso a datos). */
public final class Dominio {
    public static final int UMBRAL_BAJO_STOCK = 5;
    public static final String ESTADO_BAJO_STOCK = "Bajo stock";
    public static final String ESTADO_OK = "OK";

    private Dominio() {
    }

    /** Un producto tiene bajo stock si su cantidad es menor que el umbral. */
    public static boolean esBajoStock(int cantidad) {
        return cantidad < UMBRAL_BAJO_STOCK;
    }

    /** Devuelve el estado del producto: "Bajo stock" u "OK". */
    public static String clasificarStock(int cantidad) {
        return esBajoStock(cantidad) ? ESTADO_BAJO_STOCK : ESTADO_OK;
    }
}
