package co.com.maestria.usecase.producto;

import co.com.maestria.model.exceptions.ProductoNotFoundException;
import co.com.maestria.model.producto.Producto;
import co.com.maestria.model.producto.gateways.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductoUseCaseTest {

    private ProductoRepository productoRepository;
    private ProductoUseCase productoUseCase;

    @BeforeEach
    void setUp() {
        productoRepository = mock(ProductoRepository.class);
        productoUseCase = new ProductoUseCase(productoRepository);
    }

    @Test
    void shouldCreateProductoWithNullIdBeforeSaving() {
        Producto producto = new Producto(99L, "Laptop", "Equipo", new BigDecimal("2500"));
        Producto savedProducto = new Producto(1L, "Laptop", "Equipo", new BigDecimal("2500"));
        when(productoRepository.save(any(Producto.class))).thenReturn(savedProducto);

        Producto result = productoUseCase.crearProducto(producto);

        assertSame(savedProducto, result);
        assertNull(producto.getId());
        verify(productoRepository).save(producto);
    }

    @Test
    void shouldReturnAllProductos() {
        List<Producto> productos = List.of(
                new Producto(1L, "Laptop", "Equipo", new BigDecimal("2500")),
                new Producto(2L, "Mouse", "Periferico", new BigDecimal("50"))
        );
        when(productoRepository.findAll()).thenReturn(productos);

        List<Producto> result = productoUseCase.consultarProductos();

        assertEquals(productos, result);
        verify(productoRepository).findAll();
    }

    @Test
    void shouldThrowWhenProductoDoesNotExist() {
        when(productoRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ProductoNotFoundException.class, () -> productoUseCase.consultarProductoPorId(10L));
        verify(productoRepository).findById(10L);
    }

    @Test
    void shouldUpdateProductoUsingPathId() {
        Producto request = new Producto(999L, "Laptop", "Actualizada", new BigDecimal("3000"));
        Producto updated = new Producto(5L, "Laptop", "Actualizada", new BigDecimal("3000"));
        when(productoRepository.findById(5L)).thenReturn(Optional.of(
                new Producto(5L, "Laptop", "Anterior", new BigDecimal("2500"))
        ));
        when(productoRepository.save(any(Producto.class))).thenReturn(updated);

        Producto result = productoUseCase.actualizarProducto(5L, request);

        assertSame(updated, result);
        assertEquals(5L, request.getId());
        verify(productoRepository).findById(5L);
        verify(productoRepository).save(request);
    }

    @Test
    void shouldDeleteExistingProducto() {
        when(productoRepository.findById(7L)).thenReturn(Optional.of(
                new Producto(7L, "Teclado", "Periferico", new BigDecimal("100"))
        ));

        productoUseCase.eliminarProducto(7L);

        verify(productoRepository).findById(7L);
        verify(productoRepository).deleteById(7L);
    }

    @Test
    void shouldNotDeleteWhenProductoDoesNotExist() {
        when(productoRepository.findById(8L)).thenReturn(Optional.empty());

        assertThrows(ProductoNotFoundException.class, () -> productoUseCase.eliminarProducto(8L));
        verify(productoRepository).findById(8L);
        verify(productoRepository, never()).deleteById(8L);
    }
}
