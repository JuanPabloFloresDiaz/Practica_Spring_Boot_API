package com.zafiro.api.dto.detalleorden.request;

import java.math.BigDecimal;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de petición para crear o actualizar la entidad DetalleOrden.
 */
public record DetalleOrdenRequest(
        @Schema(description = "ID de la orden de despacho", example = "123e4567-e89b-12d3-a456-426614174000") UUID ordenId,
        @Schema(description = "ID del producto", example = "123e4567-e89b-12d3-a456-426614174000") UUID productoId,
        @Schema(description = "Cantidad del producto", example = "5") Integer cantidad,
        @Schema(description = "Precio unitario del producto", example = "15.50") BigDecimal precioUnitario,
        @Schema(description = "Subtotal del detalle", example = "77.50") BigDecimal subtotal) {
}
