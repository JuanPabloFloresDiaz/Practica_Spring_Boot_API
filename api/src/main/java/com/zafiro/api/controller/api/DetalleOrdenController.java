package com.zafiro.api.controller.api;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zafiro.api.dto.detalleorden.request.DetalleOrdenRequest;
import com.zafiro.api.dto.detalleorden.response.DetalleOrden;
import com.zafiro.api.service.DetalleOrdenService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * Controlador REST para la gestión de DetalleOrden.
 */
@RestController
@RequestMapping("/api/detalles-orden")
@Tag(name = "Detalles de Orden", description = "API para la gestión de ítems en las órdenes")
public class DetalleOrdenController {

    private final DetalleOrdenService detalleOrdenService;

    public DetalleOrdenController(DetalleOrdenService detalleOrdenService) {
        this.detalleOrdenService = detalleOrdenService;
    }

    @GetMapping
    @Operation(summary = "Obtener todos los detalles", description = "Devuelve una lista paginada de todos los detalles activos.")
    @ApiResponse(responseCode = "200", description = "Lista de detalles recuperada exitosamente")
    public ResponseEntity<Page<DetalleOrden>> getAllDetalles(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "fechaCreacion") String sortField,
            @Parameter(description = "Dirección de ordenamiento (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(detalleOrdenService.getAllDetalles(pageable));
    }

    @GetMapping("/orden/{ordenId}")
    @Operation(summary = "Obtener detalles por orden", description = "Devuelve los detalles asociados a una orden específica.")
    @ApiResponse(responseCode = "200", description = "Detalles recuperados exitosamente")
    public ResponseEntity<List<DetalleOrden>> getDetallesByOrdenId(
            @Parameter(description = "ID de la orden despachada") @PathVariable UUID ordenId) {
        return ResponseEntity.ok(detalleOrdenService.getDetallesByOrdenId(ordenId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle por ID", description = "Devuelve un detalle específico por su ID.")
    @ApiResponse(responseCode = "200", description = "Detalle recuperado exitosamente")
    @ApiResponse(responseCode = "404", description = "Detalle no encontrado")
    public ResponseEntity<DetalleOrden> getDetalleById(
            @Parameter(description = "ID del detalle") @PathVariable UUID id) {
        return ResponseEntity.ok(detalleOrdenService.getDetalleById(id));
    }

    @PostMapping
    @Operation(summary = "Crear nuevo detalle", description = "Crea un nuevo detalle para una orden (Añade un producto a la orden).")
    @ApiResponse(responseCode = "201", description = "Detalle creado exitosamente")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    @ApiResponse(responseCode = "404", description = "Orden o Producto no encontrados")
    public ResponseEntity<DetalleOrden> createDetalle(@Valid @RequestBody DetalleOrdenRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(detalleOrdenService.createDetalle(request, httpRequest));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar detalle", description = "Actualiza los datos (Ej. cantidad) de un detalle existente.")
    @ApiResponse(responseCode = "200", description = "Detalle actualizado exitosamente")
    @ApiResponse(responseCode = "404", description = "Detalle no encontrado")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    public ResponseEntity<DetalleOrden> updateDetalle(@Parameter(description = "ID del detalle") @PathVariable UUID id,
            @Valid @RequestBody DetalleOrdenRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(detalleOrdenService.updateDetalle(id, request, httpRequest));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar detalle (Soft Delete)", description = "Elimina de forma lógica un detalle de orden.")
    @ApiResponse(responseCode = "204", description = "Detalle eliminado lógicamente exitosamente")
    @ApiResponse(responseCode = "404", description = "Detalle no encontrado")
    public ResponseEntity<Void> softDeleteDetalle(@Parameter(description = "ID del detalle") @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        detalleOrdenService.softDeleteDetalle(id, httpRequest);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(summary = "Restaurar detalle", description = "Restaura un detalle que fue eliminado lógicamente.")
    @ApiResponse(responseCode = "200", description = "Detalle restaurado exitosamente")
    @ApiResponse(responseCode = "404", description = "Detalle no encontrado")
    @ApiResponse(responseCode = "409", description = "Detalle no está eliminado")
    public ResponseEntity<DetalleOrden> restoreDetalle(
            @Parameter(description = "ID del detalle") @PathVariable UUID id) {
        return ResponseEntity.ok(detalleOrdenService.restoreDetalle(id));
    }

    @DeleteMapping("/{id}/permanente")
    @Operation(summary = "Eliminar detalle permanentemente", description = "Elimina físicamente un detalle de la base de datos.")
    @ApiResponse(responseCode = "204", description = "Detalle eliminado permanentemente exitosamente")
    @ApiResponse(responseCode = "404", description = "Detalle no encontrado")
    public ResponseEntity<Void> permanentDeleteDetalle(
            @Parameter(description = "ID del detalle") @PathVariable UUID id) {
        detalleOrdenService.permanentDeleteDetalle(id);
        return ResponseEntity.noContent().build();
    }
}
