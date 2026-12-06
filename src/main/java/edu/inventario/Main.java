package edu.inventario;

import java.util.List;
import java.util.Map;

/** Uso: java tareas/Tareas.java ejecutar */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        List<Map<String, Object>> inventario = Inventario.obtenerInventario();
        System.out.println("Productos: " + inventario.size());
        inventario.stream().limit(5).forEach(System.out::println);
        System.out.println("Alertas de bajo stock: " + Alertas.generarAlertas().size());
    }
}
