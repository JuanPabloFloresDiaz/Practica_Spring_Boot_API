package com.zafiro.api.controller.api;

import java.util.Map;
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

import com.zafiro.api.dto.ordenesdespacho.request.OrdenesDespachoRequest;
import com.zafiro.api.dto.ordenesdespacho.response.OrdenDespacho;
import com.zafiro.api.service.OrdenesDespachoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * Controlador REST para la gestión de OrdenesDespacho.
 */
@RestController
@RequestMapping("/api/ordenes-despacho")
@Tag(name = "Ordenes de Despacho", description = "API para la gestión de órdenes de despacho")
public class OrdenesDespachoController {

    private final OrdenesDespachoService ordenesDespachoService;

    public OrdenesDespachoController(OrdenesDespachoService ordenesDespachoService) {
        this.ordenesDespachoService = ordenesDespachoService;
    }

    @GetMapping
    @Operation(summary = "Obtener órdenes de despacho", description = "Devuelve una lista paginada de órdenes activas.")
    @ApiResponse(responseCode = "200", description = "Lista de órdenes recuperada exitosamente")
    public ResponseEntity<Page<OrdenDespacho>> getAllOrdenes(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "fechaCreacion") String sortField,
            @Parameter(description = "Dirección de ordenamiento (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(ordenesDespachoService.getAllOrdenesDespacho(pageable));
    }

    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadísticas de órdenes", description = "Devuelve el conteo de órdenes agrupadas por estado.")
    @ApiResponse(responseCode = "200", description = "Estadísticas recuperadas exitosamente")
    public ResponseEntity<Map<String, Long>> getEstadisticas() {
        return ResponseEntity.ok(ordenesDespachoService.getEstadisticas());
    }

    @GetMapping("/eliminadas")
    @Operation(summary = "Obtener órdenes eliminadas", description = "Devuelve una lista paginada de órdenes eliminadas lógicamente.")
    @ApiResponse(responseCode = "200", description = "Lista de órdenes eliminadas recuperada exitosamente")
    public ResponseEntity<Page<OrdenDespacho>> getDeletedOrdenes(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "fechaEliminacion") String sortField,
            @Parameter(description = "Dirección de ordenamiento (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(ordenesDespachoService.getAllDeletedOrdenesDespacho(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener orden por ID", description = "Devuelve una orden de despacho específica por su ID.")
    @ApiResponse(responseCode = "200", description = "Orden recuperada exitosamente")
    @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    public ResponseEntity<OrdenDespacho> getOrdenById(
            @Parameter(description = "ID de la orden") @PathVariable UUID id) {
        return ResponseEntity.ok(ordenesDespachoService.getOrdenDespachoById(id));
    }

    @PostMapping
    @Operation(summary = "Crear nueva orden", description = "Crea una nueva orden de despacho.")
    @ApiResponse(responseCode = "201", description = "Orden creada exitosamente")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    public ResponseEntity<OrdenDespacho> createOrden(@Valid @RequestBody OrdenesDespachoRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ordenesDespachoService.createOrdenDespacho(request, httpRequest));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar orden", description = "Actualiza los datos de una orden existente.")
    @ApiResponse(responseCode = "200", description = "Orden actualizada exitosamente")
    @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    public ResponseEntity<OrdenDespacho> updateOrden(@Parameter(description = "ID de la orden") @PathVariable UUID id,
            @Valid @RequestBody OrdenesDespachoRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ordenesDespachoService.updateOrdenDespacho(id, request, httpRequest));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar orden (Soft Delete)", description = "Elimina de forma lógica una orden de despacho.")
    @ApiResponse(responseCode = "204", description = "Orden eliminada lógicamente exitosamente")
    @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    public ResponseEntity<Void> softDeleteOrden(@Parameter(description = "ID de la orden") @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        ordenesDespachoService.softDeleteOrdenDespacho(id, httpRequest);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(summary = "Restaurar orden", description = "Restaura una orden que fue eliminada lógicamente.")
    @ApiResponse(responseCode = "200", description = "Orden restaurada exitosamente")
    @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    @ApiResponse(responseCode = "409", description = "Orden no está eliminada")
    public ResponseEntity<OrdenDespacho> restoreOrden(
            @Parameter(description = "ID de la orden") @PathVariable UUID id) {
        return ResponseEntity.ok(ordenesDespachoService.restoreOrdenDespacho(id));
    }

    @DeleteMapping("/{id}/permanente")
    @Operation(summary = "Eliminar orden permanentemente", description = "Elimina físicamente una orden de la base de datos.")
    @ApiResponse(responseCode = "204", description = "Orden eliminada permanentemente exitosamente")
    @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    public ResponseEntity<Void> permanentDeleteOrden(@Parameter(description = "ID de la orden") @PathVariable UUID id) {
        ordenesDespachoService.permanentDeleteOrdenDespacho(id);
        return ResponseEntity.noContent().build();
    }
}
