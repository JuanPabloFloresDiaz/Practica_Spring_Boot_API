package com.zafiro.api.dto.productos.request;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de petición para crear o actualizar la entidad Productos.
 */
public record ProductosRequest(
        @Schema(description = "SKU del producto", example = "PROD-001") String sku,
        @Schema(description = "Nombre del producto", example = "Producto 1") String nombre,
        @Schema(description = "Descripción del producto", example = "Descripción del producto 1") String descripcion,
        @Schema(description = "Precio del producto", example = "10.00") BigDecimal precio,
        @Schema(description = "Stock del producto", example = "10") Integer stock,
        @Schema(description = "URL de la imagen del producto", example = "https://example.com/imagen.jpg") String imagenUrl) {
}
