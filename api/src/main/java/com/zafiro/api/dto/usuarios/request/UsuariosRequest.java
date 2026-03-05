package com.zafiro.api.dto.usuarios.request;

import io.swagger.v3.oas.annotations.media.Schema;

import com.zafiro.api.model.enums.Rol;

/**
 * DTO de petición para crear o actualizar la entidad Usuarios.
 */
public record UsuariosRequest(
        @Schema(description = "Nombre del usuario", example = "juancito") String username,
        @Schema(description = "Contraseña del usuario", example = "password123") String password,
        @Schema(description = "Email del usuario", example = "usuario@example.com") String email,
        @Schema(description = "URL de la imagen del usuario", example = "https://example.com/perfil.jpg") String imagenUrl,
        @Schema(description = "Rol del usuario", example = "ADMIN") Rol rol,
        @Schema(description = "Estado del usuario", example = "true") Boolean activo) {
}
