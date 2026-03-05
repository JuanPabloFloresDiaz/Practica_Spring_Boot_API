package com.zafiro.api.dto.auth.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de petición para el registro de un nuevo usuario.
 */
public record RegisterRequest(
        @Schema(description = "Nombre de usuario", example = "juancito") @NotBlank(message = "El nombre de usuario es obligatorio") @Size(min = 4, max = 50, message = "El nombre de usuario debe tener entre 4 y 50 caracteres") String username,

        @Schema(description = "Correo electrónico", example = "usuario@ejemplo.com") @NotBlank(message = "El correo electrónico es obligatorio") @Email(message = "Formato de correo inválido") String email,

        @Schema(description = "Contraseña", example = "password123") @NotBlank(message = "La contraseña es obligatoria") @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password) {
}
