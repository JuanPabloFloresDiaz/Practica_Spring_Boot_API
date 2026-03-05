package com.zafiro.api.dto.auth.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO de petición para el inicio de sesión.
 */
public record LoginRequest(
        @Schema(description = "Nombre de usuario", example = "juancito") @NotBlank(message = "El nombre de usuario es obligatorio") String username,

        @Schema(description = "Contraseña", example = "password123") @NotBlank(message = "La contraseña es obligatoria") String password) {
}
