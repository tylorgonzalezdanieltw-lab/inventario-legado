package edu.inventario;

import java.util.List;

/** Capa de servicios: casos de uso del inventario. Es el único lugar donde se recorre el inventario. */
public class InventarioService {
    private final ProductoRepositorio repositorio;

    public InventarioService() {
        this(new ProductoRepositorio());
    }

    public InventarioService(ProductoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /** Todos los productos con su estado de stock. */
    public List<ItemInventario> obtenerInventario() {
        return repositorio.listarParaInventario().stream()
                .map(p -> new ItemInventario(p.id(), p.nombre(), p.cantidad(), Dominio.clasificarStock(p.cantidad())))
                .toList();
    }

    /** Solo los productos cuya cantidad está por debajo del umbral. */
    public List<Producto> productosBajoStock() {
        return repositorio.listarParaInventario().stream()
                .filter(p -> Dominio.esBajoStock(p.cantidad()))
                .toList();
    }
}
