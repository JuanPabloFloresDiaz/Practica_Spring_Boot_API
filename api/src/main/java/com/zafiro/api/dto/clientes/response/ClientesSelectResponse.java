package com.zafiro.api.dto.clientes.response;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de respuesta ligera para la entidad Clientes, utilizado en listas
 * desplegables (Selects).
 */
public record ClientesSelectResponse(
        @Schema(description = "ID único del cliente", example = "123e4567-e89b-12d3-a456-426614174000") UUID id,
        @Schema(description = "Nombre comercial del cliente", example = "Empresa S.A.") String nombreComercial) {
}
