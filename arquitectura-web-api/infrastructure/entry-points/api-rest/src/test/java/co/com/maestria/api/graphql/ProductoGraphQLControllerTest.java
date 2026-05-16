package co.com.maestria.api.graphql;

import co.com.maestria.api.graphql.dto.ProductoInput;
import co.com.maestria.model.exceptions.ProductoNotFoundException;
import co.com.maestria.model.producto.Producto;
import co.com.maestria.usecase.producto.ProductoUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductoGraphQLControllerTest {

    private ProductoUseCase productoUseCase;
    private ProductoGraphQLController controller;

    @BeforeEach
    void setUp() {
        productoUseCase = Mockito.mock(ProductoUseCase.class);
        controller = new ProductoGraphQLController(productoUseCase);
    }

    @Test
    void shouldQueryAllProductos() {
        List<Producto> productos = List.of(
                new Producto(1L, "Laptop", "Laptop gaming", new BigDecimal("3500000")),
                new Producto(2L, "Mouse", "Mouse inalambrico", new BigDecimal("150000"))
        );
        when(productoUseCase.consultarProductos()).thenReturn(productos);

        List<Producto> resultado = controller.productos();

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Laptop");
        assertThat(resultado.get(1).getNombre()).isEqualTo("Mouse");
    }

    @Test
    void shouldQueryProductoById() {
        Producto producto = new Producto(1L, "Laptop", "Laptop gaming", new BigDecimal("3500000"));
        when(productoUseCase.consultarProductoPorId(1L)).thenReturn(producto);

        Producto resultado = controller.producto(1L);

        assertThat(resultado.getNombre()).isEqualTo("Laptop");
        assertThat(resultado.getDescripcion()).isEqualTo("Laptop gaming");
    }

    @Test
    void shouldThrowExceptionWhenProductoNotFound() {
        when(productoUseCase.consultarProductoPorId(99L))
                .thenThrow(new ProductoNotFoundException(99L));

        assertThatThrownBy(() -> controller.producto(99L))
                .isInstanceOf(ProductoNotFoundException.class);
    }

    @Test
    void shouldCreateProducto() {
        Producto creado = new Producto(1L, "Teclado", "Teclado mecanico", new BigDecimal("450000"));
        when(productoUseCase.crearProducto(any(Producto.class))).thenReturn(creado);

        ProductoInput input = new ProductoInput("Teclado", "Teclado mecanico", 450000.0);
        Producto resultado = controller.crearProducto(input);

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Teclado");
        verify(productoUseCase).crearProducto(any(Producto.class));
    }

    @Test
    void shouldActualizarProducto() {
        Producto actualizado = new Producto(1L, "Teclado Pro", "Teclado mecanico pro", new BigDecimal("800000"));
        when(productoUseCase.actualizarProducto(eq(1L), any(Producto.class))).thenReturn(actualizado);

        ProductoInput input = new ProductoInput("Teclado Pro", "Teclado mecanico pro", 800000.0);
        Producto resultado = controller.actualizarProducto(1L, input);

        assertThat(resultado.getNombre()).isEqualTo("Teclado Pro");
        verify(productoUseCase).actualizarProducto(eq(1L), any(Producto.class));
    }

    @Test
    void shouldEliminarProducto() {
        Boolean resultado = controller.eliminarProducto(1L);

        assertThat(resultado).isTrue();
        verify(productoUseCase).eliminarProducto(1L);
    }
}



