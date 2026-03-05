package com.zafiro.api.dto.usuarios.response;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de respuesta ligera para la entidad Usuarios, utilizado en listas
 * desplegables (Selects).
 */
public record UsuariosSelectResponse(
        @Schema(description = "ID único del usuario", example = "123e4567-e89b-12d3-a456-426614174000") UUID id,
        @Schema(description = "Nombre del usuario", example = "juancito") String username) {
}
