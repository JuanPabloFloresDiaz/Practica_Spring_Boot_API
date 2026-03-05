package com.zafiro.api.dto.productos.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de respuesta para la entidad Producto.
 */
public record Productos(
                @Schema(description = "ID único del producto", example = "123e4567-e89b-12d3-a456-426614174000") UUID id,
                @Schema(description = "SKU del producto", example = "PROD-001") String sku,
                @Schema(description = "Nombre del producto", example = "Producto 1") String nombre,
                @Schema(description = "Descripción del producto", example = "Descripción del producto 1") String descripcion,
                @Schema(description = "Precio del producto", example = "10.00") BigDecimal precio,
                @Schema(description = "Stock del producto", example = "10") Integer stock,
                @Schema(description = "URL de la imagen del producto", example = "https://example.com/imagen.jpg") String imagenUrl,
                @Schema(description = "Fecha de creación del producto", example = "2022-01-01T00:00:00") LocalDateTime fechaCreacion,
                @Schema(description = "Fecha de modificación del producto", example = "2022-01-01T00:00:00") LocalDateTime fechaModificacion,
                @Schema(description = "Fecha de eliminación del producto", example = "2022-01-01T00:00:00") LocalDateTime fechaEliminacion,
                @Schema(description = "Usuario que creó el registro", example = "admin") String creadoPor,
                @Schema(description = "Usuario que modificó el registro", example = "admin") String modificadoPor,
                @Schema(description = "Usuario que eliminó el registro", example = "admin") String eliminadoPor) {

}
