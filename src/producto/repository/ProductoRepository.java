package producto.repository;

import common.enums.Categoria;
import producto.domain.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository {

    void create (Producto producto);
    void update (Producto producto);
    void delete (Producto producto);

    Optional<Producto> getProducto (int negocioId, int id);

    List<Producto> getProductos (int negocioId);
    List<Producto> getProductosPorCategoria (int negocioId, Categoria categoria);

}
