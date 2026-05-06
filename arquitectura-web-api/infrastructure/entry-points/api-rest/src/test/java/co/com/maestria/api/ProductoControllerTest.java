package co.com.maestria.api;

import co.com.maestria.api.handler.ApiExceptionHandler;
import co.com.maestria.api.mapper.ProductoApiMapper;
import co.com.maestria.model.exceptions.ProductoNotFoundException;
import co.com.maestria.model.producto.Producto;
import co.com.maestria.usecase.producto.ProductoUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductoControllerTest {

    private MockMvc mockMvc;
    private ProductoUseCase productoUseCase;

    @BeforeEach
    void setUp() {
        productoUseCase = Mockito.mock(ProductoUseCase.class);
        ProductoController controller = new ProductoController(productoUseCase, new ProductoApiMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void shouldCreateProducto() throws Exception {
        Producto producto = new Producto(1L, "Laptop Lenovo", "Laptop para desarrollo", new BigDecimal("3500000"));
        when(productoUseCase.crearProducto(any(Producto.class))).thenReturn(producto);

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Laptop Lenovo",
                                  "descripcion": "Laptop para desarrollo",
                                  "precio": 3500000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Laptop Lenovo"));
    }

    @Test
    void shouldGetProductoById() throws Exception {
        Producto producto = new Producto(1L, "Laptop Lenovo", "Laptop para desarrollo", new BigDecimal("3500000"));
        when(productoUseCase.consultarProductoPorId(1L)).thenReturn(producto);

        mockMvc.perform(get("/api/v1/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.descripcion").value("Laptop para desarrollo"));
    }

    @Test
    void shouldReturnNotFoundWhenProductoDoesNotExist() throws Exception {
        when(productoUseCase.consultarProductoPorId(99L)).thenThrow(new ProductoNotFoundException(99L));

        mockMvc.perform(get("/api/v1/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("PRODUCTO_NO_ENCONTRADO"))
                .andExpect(jsonPath("$.codigoHttp").value(404));
    }

    @Test
    void shouldReturnBadRequestWhenProductoIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "",
                                  "descripcion": "",
                                  "precio": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.codigoHttp").value(400))
                .andExpect(jsonPath("$.mensajeTecnico").value(org.hamcrest.Matchers.containsString("nombre")));
    }
}
