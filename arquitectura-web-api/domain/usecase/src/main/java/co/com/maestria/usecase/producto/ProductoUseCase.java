package co.com.maestria.usecase.producto;

import co.com.maestria.model.exceptions.ProductoNotFoundException;
import co.com.maestria.model.producto.Producto;
import co.com.maestria.model.producto.gateways.ProductoRepository;

import java.util.List;

public class ProductoUseCase {

    private final ProductoRepository productoRepository;

    public ProductoUseCase(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Producto crearProducto(Producto producto) {
        producto.setId(null);
        return productoRepository.save(producto);
    }

    public List<Producto> consultarProductos() {
        return productoRepository.findAll();
    }

    public Producto consultarProductoPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException(id));
    }

    public Producto actualizarProducto(Long id, Producto producto) {
        consultarProductoPorId(id);
        producto.setId(id);
        return productoRepository.save(producto);
    }

    public void eliminarProducto(Long id) {
        consultarProductoPorId(id);
        productoRepository.deleteById(id);
    }
}
