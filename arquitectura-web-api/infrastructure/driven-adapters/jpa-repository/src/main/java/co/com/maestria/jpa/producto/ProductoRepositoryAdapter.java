package co.com.maestria.jpa.producto;

import co.com.maestria.model.producto.Producto;
import co.com.maestria.model.producto.gateways.ProductoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductoRepositoryAdapter implements ProductoRepository {

    private final ProductoDataRepository productoDataRepository;
    private final ProductoDataMapper productoDataMapper;

    public ProductoRepositoryAdapter(ProductoDataRepository productoDataRepository,
                                     ProductoDataMapper productoDataMapper) {
        this.productoDataRepository = productoDataRepository;
        this.productoDataMapper = productoDataMapper;
    }

    @Override
    public Producto save(Producto producto) {
        ProductoData saved = productoDataRepository.save(productoDataMapper.toData(producto));
        return productoDataMapper.toDomain(saved);
    }

    @Override
    public List<Producto> findAll() {
        return productoDataRepository.findAll()
                .stream()
                .map(productoDataMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Producto> findById(Long id) {
        return productoDataRepository.findById(id)
                .map(productoDataMapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        productoDataRepository.deleteById(id);
    }
}
