package co.com.maestria.model.exceptions;

public class ProductoNotFoundException extends BusinessException {

    public ProductoNotFoundException(Long id) {
        super(
                "PRODUCTO_NO_ENCONTRADO",
                "El producto solicitado no existe.",
                "No se encontro producto con id: " + id,
                404
        );
    }
}
