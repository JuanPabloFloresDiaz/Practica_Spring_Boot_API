package com.zafiro.api.dto.ordenesdespacho.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

import com.zafiro.api.dto.clientes.response.Clientes;
import com.zafiro.api.dto.usuarios.response.Usuarios;
import com.zafiro.api.model.enums.Estado;

/**
 * DTO de respuesta para la entidad OrdenesDespacho.
 */
public record OrdenDespacho(
        @Schema(description = "ID único de la orden de despacho", example = "123e4567-e89b-12d3-a456-426614174000") UUID id,
        @Schema(description = "Cliente asociado a la orden") Clientes cliente,
        @Schema(description = "Usuario asociado a la orden") Usuarios usuario,
        @Schema(description = "Fecha de emisión de la orden", example = "2023-01-01T10:00:00") LocalDateTime fechaEmision,
        @Schema(description = "Estado de la orden", example = "PENDIENTE") Estado estado,
        @Schema(description = "Total de la orden de despacho", example = "150.00") BigDecimal total,
        @Schema(description = "Fecha de creación del registro", example = "2023-01-01T00:00:00") LocalDateTime fechaCreacion,
        @Schema(description = "Fecha de modificación del registro", example = "2023-01-01T00:00:00") LocalDateTime fechaModificacion,
        @Schema(description = "Fecha de eliminación del registro", example = "2023-01-01T00:00:00") LocalDateTime fechaEliminacion,
        @Schema(description = "Usuario que creó el registro", example = "admin") String creadoPor,
        @Schema(description = "Usuario que modificó el registro", example = "admin") String modificadoPor,
        @Schema(description = "Usuario que eliminó el registro", example = "admin") String eliminadoPor) {
}
