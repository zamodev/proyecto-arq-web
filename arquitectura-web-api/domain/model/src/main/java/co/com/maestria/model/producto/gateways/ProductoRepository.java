package co.com.maestria.model.producto.gateways;

import co.com.maestria.model.producto.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository {

    Producto save(Producto producto);

    List<Producto> findAll();

    Optional<Producto> findById(Long id);

    void deleteById(Long id);
}
