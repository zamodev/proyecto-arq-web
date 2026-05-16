package co.com.maestria.api.graphql.dto;
/**
 * DTO de entrada para las mutations de GraphQL (crearProducto / actualizarProducto).
 * Spring for GraphQL mapea automáticamente el objeto 'input' del schema a este record.
 *
 * Usa Double para 'precio' porque el scalar Float de GraphQL se representa
 * como Double en Java. El controller convierte a BigDecimal al llamar al UseCase.
 */
public record ProductoInput(
        String nombre,
        String descripcion,
        Double precio
) {
}
