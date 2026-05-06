package co.com.maestria.api.dto;

public record ErrorResponse(
        String codigo,
        String mensajeUsuario,
        String mensajeTecnico,
        int codigoHttp
) {
}
