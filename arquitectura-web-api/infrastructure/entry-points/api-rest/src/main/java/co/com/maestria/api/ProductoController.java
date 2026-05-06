package co.com.maestria.api;

import co.com.maestria.api.dto.ProductoRequest;
import co.com.maestria.api.dto.ProductoResponse;
import co.com.maestria.api.mapper.ProductoApiMapper;
import co.com.maestria.model.producto.Producto;
import co.com.maestria.usecase.producto.ProductoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {

    private final ProductoUseCase productoUseCase;
    private final ProductoApiMapper productoApiMapper;

    public ProductoController(ProductoUseCase productoUseCase, ProductoApiMapper productoApiMapper) {
        this.productoUseCase = productoUseCase;
        this.productoApiMapper = productoApiMapper;
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crearProducto(@Valid @RequestBody ProductoRequest request) {
        Producto creado = productoUseCase.crearProducto(productoApiMapper.toDomain(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.getId())
                .toUri();
        return ResponseEntity.created(location).body(productoApiMapper.toResponse(creado));
    }

    @GetMapping
    public ResponseEntity<List<ProductoResponse>> consultarProductos() {
        List<ProductoResponse> productos = productoUseCase.consultarProductos()
                .stream()
                .map(productoApiMapper::toResponse)
                .toList();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> consultarProductoPorId(@PathVariable("id") Long id) {
        return ResponseEntity.ok(productoApiMapper.toResponse(productoUseCase.consultarProductoPorId(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> actualizarProducto(@PathVariable("id") Long id,
                                                               @Valid @RequestBody ProductoRequest request) {
        Producto actualizado = productoUseCase.actualizarProducto(id, productoApiMapper.toDomain(request));
        return ResponseEntity.ok(productoApiMapper.toResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable("id") Long id) {
        productoUseCase.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }
}
