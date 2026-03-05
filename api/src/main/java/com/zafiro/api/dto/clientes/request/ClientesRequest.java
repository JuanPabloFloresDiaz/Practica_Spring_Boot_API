package com.zafiro.api.dto.clientes.request;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de petición para crear o actualizar la entidad Clientes.
 */
public record ClientesRequest(
        @Schema(description = "Nombre comercial del cliente", example = "Empresa S.A.") String nombreComercial,
        @Schema(description = "NRC del cliente", example = "123456-7") String nrc,
        @Schema(description = "Nombre del contacto del cliente", example = "Juan Perez") String contactoNombre,
        @Schema(description = "Dirección del cliente", example = "Calle Falsa 123") String direccion) {
}
