package co.com.maestria.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank(message = "nombre no puede ser nulo ni vacio")
        String nombre,
        @NotBlank(message = "descripcion no puede ser nula ni vacia")
        String descripcion,
        @NotNull(message = "precio no puede ser nulo")
        @Positive(message = "precio debe ser mayor que cero")
        BigDecimal precio
) {
}
