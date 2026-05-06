package co.com.maestria.api.mapper;

import co.com.maestria.api.dto.ProductoRequest;
import co.com.maestria.api.dto.ProductoResponse;
import co.com.maestria.model.producto.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoApiMapper {

    public Producto toDomain(ProductoRequest request) {
        return new Producto(null, request.nombre(), request.descripcion(), request.precio());
    }

    public ProductoResponse toResponse(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio()
        );
    }
}
