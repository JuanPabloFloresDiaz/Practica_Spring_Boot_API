package com.zafiro.api.dto.ordenesdespacho.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

import com.zafiro.api.model.enums.Estado;

/**
 * DTO de petición para crear o actualizar la entidad OrdenesDespacho.
 */
public record OrdenesDespachoRequest(
        @Schema(description = "ID del cliente", example = "123e4567-e89b-12d3-a456-426614174000") UUID clienteId,
        @Schema(description = "ID del usuario", example = "123e4567-e89b-12d3-a456-426614174000") UUID usuarioId,
        @Schema(description = "Fecha de emisión de la orden", example = "2023-01-01T10:00:00") LocalDateTime fechaEmision,
        @Schema(description = "Estado de la orden", example = "PENDIENTE") Estado estado,
        @Schema(description = "Total de la orden de despacho", example = "150.00") BigDecimal total) {
}
