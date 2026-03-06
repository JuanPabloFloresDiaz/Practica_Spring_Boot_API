package com.zafiro.api.dto.productos.response;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de respuesta ligera para la entidad Productos, utilizado en listas
 * desplegables (Selects).
 */
public record ProductosSelectResponse(
                @Schema(description = "ID único del producto", example = "123e4567-e89b-12d3-a456-426614174000") UUID id,
                @Schema(description = "SKU del producto", example = "PROD-001") String sku,
                @Schema(description = "Nombre del producto", example = "Producto 1") String nombre,
                @Schema(description = "Precio del producto", example = "10.00") java.math.BigDecimal precio) {
}
