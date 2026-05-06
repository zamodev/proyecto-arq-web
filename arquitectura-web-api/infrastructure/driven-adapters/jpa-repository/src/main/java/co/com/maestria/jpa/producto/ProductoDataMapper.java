package co.com.maestria.jpa.producto;

import co.com.maestria.model.producto.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoDataMapper {

    public Producto toDomain(ProductoData data) {
        return new Producto(
                data.getId(),
                data.getNombre(),
                data.getDescripcion(),
                data.getPrecio()
        );
    }

    public ProductoData toData(Producto producto) {
        ProductoData data = new ProductoData();
        data.setId(producto.getId());
        data.setNombre(producto.getNombre());
        data.setDescripcion(producto.getDescripcion());
        data.setPrecio(producto.getPrecio());
        return data;
    }
}
