package com.zafiro.api.dto.detalleorden.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

import com.zafiro.api.dto.ordenesdespacho.response.OrdenDespacho;
import com.zafiro.api.dto.productos.response.Productos;

/**
 * DTO de respuesta para la entidad DetalleOrden.
 */
public record DetalleOrden(
        @Schema(description = "ID único del detalle de orden", example = "123e4567-e89b-12d3-a456-426614174000") UUID id,
        @Schema(description = "Orden de despacho asociada al detalle") OrdenDespacho orden,
        @Schema(description = "Producto asociado al detalle") Productos producto,
        @Schema(description = "Cantidad del producto", example = "5") Integer cantidad,
        @Schema(description = "Precio unitario del producto", example = "15.50") BigDecimal precioUnitario,
        @Schema(description = "Subtotal del detalle", example = "77.50") BigDecimal subtotal,
        @Schema(description = "Fecha de creación del registro", example = "2023-01-01T00:00:00") LocalDateTime fechaCreacion,
        @Schema(description = "Fecha de modificación del registro", example = "2023-01-01T00:00:00") LocalDateTime fechaModificacion,
        @Schema(description = "Fecha de eliminación del registro", example = "2023-01-01T00:00:00") LocalDateTime fechaEliminacion,
        @Schema(description = "Usuario que creó el registro", example = "admin") String creadoPor,
        @Schema(description = "Usuario que modificó el registro", example = "admin") String modificadoPor,
        @Schema(description = "Usuario que eliminó el registro", example = "admin") String eliminadoPor) {
}
