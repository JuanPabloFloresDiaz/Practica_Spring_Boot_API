package com.zafiro.api.dto.auth.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de respuesta para operaciones de autenticación.
 */
public record AuthResponse(
        @Schema(description = "Token JWT de acceso", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...") String token,

        @Schema(description = "Nombre de usuario", example = "juancito") String username,

        @Schema(description = "Rol del usuario", example = "USER") String rol) {
}
