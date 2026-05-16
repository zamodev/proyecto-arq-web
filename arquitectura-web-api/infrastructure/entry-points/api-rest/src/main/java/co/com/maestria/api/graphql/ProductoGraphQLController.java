package co.com.maestria.api.graphql;

import co.com.maestria.api.graphql.dto.ProductoInput;
import co.com.maestria.model.producto.Producto;
import co.com.maestria.usecase.producto.ProductoUseCase;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class ProductoGraphQLController {

    private final ProductoUseCase productoUseCase;

    public ProductoGraphQLController(ProductoUseCase productoUseCase) {
        this.productoUseCase = productoUseCase;
    }

    @QueryMapping
    public List<Producto> productos() {
        return productoUseCase.consultarProductos();
    }

    @QueryMapping
    public Producto producto(@Argument("id") Long id) {
        return productoUseCase.consultarProductoPorId(id);
    }

    @MutationMapping
    public Producto crearProducto(@Argument("input") ProductoInput input) {
        return productoUseCase.crearProducto(toProducto(input));
    }

    @MutationMapping
    public Producto actualizarProducto(@Argument("id") Long id, @Argument("input") ProductoInput input) {
        return productoUseCase.actualizarProducto(id, toProducto(input));
    }

    @MutationMapping
    public Boolean eliminarProducto(@Argument("id") Long id) {
        productoUseCase.eliminarProducto(id);
        return true;
    }

    private Producto toProducto(ProductoInput input) {
        return new Producto(
                null,
                input.nombre(),
                input.descripcion(),
                BigDecimal.valueOf(input.precio())
        );
    }
}
