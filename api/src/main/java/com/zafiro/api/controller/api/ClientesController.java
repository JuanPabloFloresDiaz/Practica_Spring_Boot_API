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

import com.zafiro.api.dto.clientes.request.ClientesRequest;
import com.zafiro.api.dto.clientes.response.Clientes;
import com.zafiro.api.dto.clientes.response.ClientesSelectResponse;
import com.zafiro.api.service.ClientesService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * Controlador REST para la gestión de Clientes.
 */
@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "API para la gestión de clientes")
public class ClientesController {

    private final ClientesService clientesService;

    public ClientesController(ClientesService clientesService) {
        this.clientesService = clientesService;
    }

    @GetMapping
    @Operation(summary = "Obtener clientes", description = "Devuelve una lista paginada de clientes activos.")
    @ApiResponse(responseCode = "200", description = "Lista de clientes recuperada exitosamente")
    public ResponseEntity<Page<Clientes>> getAllClientes(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "fechaCreacion") String sortField,
            @Parameter(description = "Dirección de ordenamiento (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(clientesService.getAllClientes(pageable));
    }

    @GetMapping("/select")
    @Operation(summary = "Obtener clientes para select", description = "Devuelve una lista no paginada de clientes activos para listas desplegables.")
    @ApiResponse(responseCode = "200", description = "Lista de clientes recuperada exitosamente")
    public ResponseEntity<List<ClientesSelectResponse>> getAllClientesForSelect() {
        return ResponseEntity.ok(clientesService.getAllClientesForSelect());
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Obtener clientes eliminados", description = "Devuelve una lista paginada de clientes eliminados lógicamente.")
    @ApiResponse(responseCode = "200", description = "Lista de clientes eliminados recuperada exitosamente")
    public ResponseEntity<Page<Clientes>> getDeletedClientes(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "fechaEliminacion") String sortField,
            @Parameter(description = "Dirección de ordenamiento (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(clientesService.getAllDeletedClientes(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cliente por ID", description = "Devuelve un cliente específico por su ID.")
    @ApiResponse(responseCode = "200", description = "Cliente recuperado exitosamente")
    @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    public ResponseEntity<Clientes> getClienteById(@Parameter(description = "ID del cliente") @PathVariable UUID id) {
        return ResponseEntity.ok(clientesService.getClienteById(id));
    }

    @PostMapping
    @Operation(summary = "Crear nuevo cliente", description = "Crea un nuevo registro de cliente.")
    @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    @ApiResponse(responseCode = "409", description = "Conflicto por datos duplicados (ej: NRC)")
    public ResponseEntity<Clientes> createCliente(@Valid @RequestBody ClientesRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientesService.createCliente(request, httpRequest));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cliente", description = "Actualiza los datos de un cliente existente.")
    @ApiResponse(responseCode = "200", description = "Cliente actualizado exitosamente")
    @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    @ApiResponse(responseCode = "409", description = "Conflicto por datos duplicados (ej: NRC)")
    public ResponseEntity<Clientes> updateCliente(@Parameter(description = "ID del cliente") @PathVariable UUID id,
            @Valid @RequestBody ClientesRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(clientesService.updateCliente(id, request, httpRequest));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cliente (Soft Delete)", description = "Elimina de forma lógica un cliente.")
    @ApiResponse(responseCode = "204", description = "Cliente eliminado lógicamente exitosamente")
    @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    public ResponseEntity<Void> softDeleteCliente(@Parameter(description = "ID del cliente") @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        clientesService.softDeleteCliente(id, httpRequest);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(summary = "Restaurar cliente", description = "Restaura un cliente que fue eliminado lógicamente.")
    @ApiResponse(responseCode = "200", description = "Cliente restaurado exitosamente")
    @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    @ApiResponse(responseCode = "409", description = "Cliente no está eliminado")
    public ResponseEntity<Clientes> restoreCliente(@Parameter(description = "ID del cliente") @PathVariable UUID id) {
        return ResponseEntity.ok(clientesService.restoreCliente(id));
    }

    @DeleteMapping("/{id}/permanente")
    @Operation(summary = "Eliminar cliente de forma permanente", description = "Elimina permanentemente un cliente de la base de datos.")
    @ApiResponse(responseCode = "204", description = "Cliente eliminado permanentemente exitosamente")
    @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    public ResponseEntity<Void> permanentDeleteCliente(
            @Parameter(description = "ID del cliente") @PathVariable UUID id) {
        clientesService.permanentDeleteCliente(id);
        return ResponseEntity.noContent().build();
    }
}
