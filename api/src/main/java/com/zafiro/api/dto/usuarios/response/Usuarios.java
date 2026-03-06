package com.zafiro.api.dto.usuarios.response;

import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de respuesta para la entidad Usuario.
 * No incluye el password_hash por seguridad.
 */
public record Usuarios(
                @Schema(description = "ID único del usuario", example = "123e4567-e89b-12d3-a456-426614174000") UUID id,
                @Schema(description = "Nombre del usuario", example = "Juan Perez") String username,
                @Schema(description = "Email del usuario", example = "[EMAIL_ADDRESS]") String email,
                @Schema(description = "Rol del usuario", example = "ADMIN") String rol,
                @Schema(description = "Estado del usuario", example = "true") Boolean activo,
                @Schema(description = "Fecha de creación del usuario", example = "2022-01-01T00:00:00") LocalDateTime fechaCreacion,
                @Schema(description = "Fecha de modificación del usuario", example = "2022-01-01T00:00:00") LocalDateTime fechaModificacion,
                @Schema(description = "Fecha de eliminación del usuario", example = "2022-01-01T00:00:00") LocalDateTime fechaEliminacion,
                @Schema(description = "Usuario que creó el registro", example = "admin") String creadoPor,
                @Schema(description = "Usuario que modificó el registro", example = "admin") String modificadoPor,
                @Schema(description = "Usuario que eliminó el registro", example = "admin") String eliminadoPor) {
}
