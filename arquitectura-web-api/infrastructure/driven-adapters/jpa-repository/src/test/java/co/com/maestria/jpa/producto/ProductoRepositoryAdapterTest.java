package co.com.maestria.jpa.producto;

import co.com.maestria.model.producto.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductoRepositoryAdapterTest {

    private ProductoDataRepository productoDataRepository;
    private ProductoDataMapper productoDataMapper;
    private ProductoRepositoryAdapter productoRepositoryAdapter;

    @BeforeEach
    void setUp() {
        productoDataRepository = mock(ProductoDataRepository.class);
        productoDataMapper = mock(ProductoDataMapper.class);
        productoRepositoryAdapter = new ProductoRepositoryAdapter(productoDataRepository, productoDataMapper);
    }

    @Test
    void shouldSaveProductoUsingMapper() {
        Producto producto = new Producto(null, "Laptop", "Equipo", new BigDecimal("2500"));
        ProductoData productoData = buildProductoData(1L, "Laptop", "Equipo", new BigDecimal("2500"));
        Producto savedProducto = new Producto(1L, "Laptop", "Equipo", new BigDecimal("2500"));
        when(productoDataMapper.toData(producto)).thenReturn(productoData);
        when(productoDataRepository.save(productoData)).thenReturn(productoData);
        when(productoDataMapper.toDomain(productoData)).thenReturn(savedProducto);

        Producto result = productoRepositoryAdapter.save(producto);

        assertSame(savedProducto, result);
        verify(productoDataMapper).toData(producto);
        verify(productoDataRepository).save(productoData);
        verify(productoDataMapper).toDomain(productoData);
    }

    @Test
    void shouldReturnMappedProductosWhenFindingAll() {
        ProductoData productoData = buildProductoData(1L, "Laptop", "Equipo", new BigDecimal("2500"));
        Producto producto = new Producto(1L, "Laptop", "Equipo", new BigDecimal("2500"));
        when(productoDataRepository.findAll()).thenReturn(List.of(productoData));
        when(productoDataMapper.toDomain(productoData)).thenReturn(producto);

        List<Producto> result = productoRepositoryAdapter.findAll();

        assertEquals(1, result.size());
        assertSame(producto, result.getFirst());
        verify(productoDataRepository).findAll();
        verify(productoDataMapper).toDomain(productoData);
    }

    @Test
    void shouldReturnEmptyOptionalWhenProductoIsNotFound() {
        when(productoDataRepository.findById(15L)).thenReturn(Optional.empty());

        Optional<Producto> result = productoRepositoryAdapter.findById(15L);

        assertTrue(result.isEmpty());
        verify(productoDataRepository).findById(15L);
    }

    @Test
    void shouldDeleteProductoById() {
        productoRepositoryAdapter.deleteById(3L);

        verify(productoDataRepository).deleteById(3L);
    }

    private ProductoData buildProductoData(Long id, String nombre, String descripcion, BigDecimal precio) {
        ProductoData data = new ProductoData();
        data.setId(id);
        data.setNombre(nombre);
        data.setDescripcion(descripcion);
        data.setPrecio(precio);
        return data;
    }
}
