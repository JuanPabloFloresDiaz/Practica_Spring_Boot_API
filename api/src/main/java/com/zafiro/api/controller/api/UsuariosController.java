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

import com.zafiro.api.dto.usuarios.request.UsuariosRequest;
import com.zafiro.api.dto.usuarios.response.Usuarios;
import com.zafiro.api.dto.usuarios.response.UsuariosSelectResponse;
import com.zafiro.api.service.UsuariosService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * Controlador REST para la gestión de Usuarios.
 */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "API para la gestión de usuarios (CRUD interno)")
public class UsuariosController {

    private final UsuariosService usuariosService;

    public UsuariosController(UsuariosService usuariosService) {
        this.usuariosService = usuariosService;
    }

    @GetMapping
    @Operation(summary = "Obtener usuarios", description = "Devuelve una lista paginada de usuarios activos.")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios recuperada exitosamente")
    public ResponseEntity<Page<Usuarios>> getAllUsuarios(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "fechaCreacion") String sortField,
            @Parameter(description = "Dirección de ordenamiento (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(usuariosService.getAllUsuarios(pageable));
    }

    @GetMapping("/select")
    @Operation(summary = "Obtener usuarios para select", description = "Devuelve una lista no paginada de usuarios activos para listas desplegables.")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios recuperada exitosamente")
    public ResponseEntity<List<UsuariosSelectResponse>> getAllUsuariosForSelect() {
        return ResponseEntity.ok(usuariosService.getAllUsuariosForSelect());
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Obtener usuarios eliminados", description = "Devuelve una lista paginada de usuarios eliminados lógicamente.")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios eliminados recuperada exitosamente")
    public ResponseEntity<Page<Usuarios>> getDeletedUsuarios(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "fechaEliminacion") String sortField,
            @Parameter(description = "Dirección de ordenamiento (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(usuariosService.getAllDeletedUsuarios(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID", description = "Devuelve un usuario específico por su ID.")
    @ApiResponse(responseCode = "200", description = "Usuario recuperado exitosamente")
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    public ResponseEntity<Usuarios> getUsuarioById(@Parameter(description = "ID del usuario") @PathVariable UUID id) {
        return ResponseEntity.ok(usuariosService.getUsuarioById(id));
    }

    @PostMapping
    @Operation(summary = "Crear nuevo usuario", description = "Crea un nuevo registro de usuario.")
    @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    @ApiResponse(responseCode = "409", description = "Conflicto por datos duplicados (ej: email/username)")
    public ResponseEntity<Usuarios> createUsuario(@Valid @RequestBody UsuariosRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuariosService.createUsuario(request, httpRequest));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario", description = "Actualiza los datos de un usuario existente.")
    @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente")
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    @ApiResponse(responseCode = "409", description = "Conflicto por datos duplicados (ej: email/username)")
    public ResponseEntity<Usuarios> updateUsuario(@Parameter(description = "ID del usuario") @PathVariable UUID id,
            @Valid @RequestBody UsuariosRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(usuariosService.updateUsuario(id, request, httpRequest));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario (Soft Delete)", description = "Elimina de forma lógica un usuario.")
    @ApiResponse(responseCode = "204", description = "Usuario eliminado lógicamente exitosamente")
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    public ResponseEntity<Void> softDeleteUsuario(@Parameter(description = "ID del usuario") @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        usuariosService.softDeleteUsuario(id, httpRequest);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(summary = "Restaurar usuario", description = "Restaura un usuario que fue eliminado lógicamente.")
    @ApiResponse(responseCode = "200", description = "Usuario restaurado exitosamente")
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    @ApiResponse(responseCode = "409", description = "Usuario no está eliminado")
    public ResponseEntity<Usuarios> restoreUsuario(@Parameter(description = "ID del usuario") @PathVariable UUID id) {
        return ResponseEntity.ok(usuariosService.restoreUsuario(id));
    }

    @DeleteMapping("/{id}/permanente")
    @Operation(summary = "Eliminar usuario de forma permanente", description = "Elimina permanentemente un usuario de la base de datos.")
    @ApiResponse(responseCode = "204", description = "Usuario eliminado permanentemente exitosamente")
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    public ResponseEntity<Void> permanentDeleteUsuario(
            @Parameter(description = "ID del usuario") @PathVariable UUID id) {
        usuariosService.permanentDeleteUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
