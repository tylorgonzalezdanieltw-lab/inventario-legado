# Sistema de gestión de inventario (módulo legado simulado, versión Java)

Proyecto de la actividad "Intervención técnica sobre un módulo legado" (Unidad 2).
`Inventario.obtenerInventario()` (más tres copias de su lógica en `Reportes`, `Alertas` y `Exportacion`)
es el código del anexo. Solo necesitas un **JDK 17 o superior**; no usa Maven.

```bash
java tareas/Tareas.java descargar      # baja las librerías a lib/ (una sola vez)
java tareas/Tareas.java sembrar        # crea data/inventario.db (50.000 productos)
java tareas/Tareas.java ejecutar       # inventario y alertas
java tareas/Tareas.java probar         # pruebas JUnit (disponibles en la rama de refactorización)
java tareas/Tareas.java ayuda          # lista de comandos
```
