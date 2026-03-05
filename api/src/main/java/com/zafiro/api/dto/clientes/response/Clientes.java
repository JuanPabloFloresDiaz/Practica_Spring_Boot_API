package com.zafiro.api.dto.clientes.response;

import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de respuesta para la entidad Clientes.
 */
public record Clientes(
        @Schema(description = "ID único del cliente", example = "123e4567-e89b-12d3-a456-426614174000") UUID id,
        @Schema(description = "Nombre comercial del cliente", example = "Empresa S.A.") String nombreComercial,
        @Schema(description = "NRC del cliente", example = "123456-7") String nrc,
        @Schema(description = "Nombre del contacto del cliente", example = "Juan Perez") String contactoNombre,
        @Schema(description = "Dirección del cliente", example = "Calle Falsa 123") String direccion,
        @Schema(description = "Fecha de creación del registro", example = "2023-01-01T00:00:00") LocalDateTime fechaCreacion,
        @Schema(description = "Fecha de modificación del registro", example = "2023-01-01T00:00:00") LocalDateTime fechaModificacion,
        @Schema(description = "Fecha de eliminación del registro", example = "2023-01-01T00:00:00") LocalDateTime fechaEliminacion,
        @Schema(description = "Usuario que creó el registro", example = "admin") String creadoPor,
        @Schema(description = "Usuario que modificó el registro", example = "admin") String modificadoPor,
        @Schema(description = "Usuario que eliminó el registro", example = "admin") String eliminadoPor) {
}
