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

import com.zafiro.api.dto.productos.request.ProductosRequest;
import com.zafiro.api.dto.productos.response.Productos;
import com.zafiro.api.dto.productos.response.ProductosSelectResponse;
import com.zafiro.api.service.ProductosService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * Controlador REST para la gestión de Productos.
 */
@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "API para la gestión del catálogo de productos")
public class ProductosController {

    private final ProductosService productosService;

    public ProductosController(ProductosService productosService) {
        this.productosService = productosService;
    }

    @GetMapping
    @Operation(summary = "Obtener productos", description = "Devuelve una lista paginada de productos activos.")
    @ApiResponse(responseCode = "200", description = "Lista de productos recuperada exitosamente")
    public ResponseEntity<Page<Productos>> getAllProductos(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "fechaCreacion") String sortField,
            @Parameter(description = "Dirección de ordenamiento (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(productosService.getAllProductos(pageable));
    }

    @GetMapping("/select")
    @Operation(summary = "Obtener productos para select", description = "Devuelve una lista no paginada de productos activos (con stock) para listas desplegables.")
    @ApiResponse(responseCode = "200", description = "Lista de productos recuperada exitosamente")
    public ResponseEntity<List<ProductosSelectResponse>> getAllProductosForSelect() {
        return ResponseEntity.ok(productosService.getAllProductosForSelect());
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Obtener productos eliminados", description = "Devuelve una lista paginada de productos eliminados lógicamente.")
    @ApiResponse(responseCode = "200", description = "Lista de productos eliminados recuperada exitosamente")
    public ResponseEntity<Page<Productos>> getDeletedProductos(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "fechaEliminacion") String sortField,
            @Parameter(description = "Dirección de ordenamiento (asc/desc)") @RequestParam(defaultValue = "desc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return ResponseEntity.ok(productosService.getAllDeletedProductos(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID", description = "Devuelve un producto específico por su ID.")
    @ApiResponse(responseCode = "200", description = "Producto recuperado exitosamente")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<Productos> getProductoById(
            @Parameter(description = "ID del producto") @PathVariable UUID id) {
        return ResponseEntity.ok(productosService.getProductoById(id));
    }

    @PostMapping
    @Operation(summary = "Crear nuevo producto", description = "Crea un nuevo registro de producto.")
    @ApiResponse(responseCode = "201", description = "Producto creado exitosamente")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    @ApiResponse(responseCode = "409", description = "Conflicto por datos duplicados (ej: SKU)")
    public ResponseEntity<Productos> createProducto(@Valid @RequestBody ProductosRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productosService.createProducto(request, httpRequest));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto", description = "Actualiza los datos de un producto existente.")
    @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    @ApiResponse(responseCode = "400", description = "Petición inválida")
    @ApiResponse(responseCode = "409", description = "Conflicto por datos duplicados (ej: SKU)")
    public ResponseEntity<Productos> updateProducto(@Parameter(description = "ID del producto") @PathVariable UUID id,
            @Valid @RequestBody ProductosRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(productosService.updateProducto(id, request, httpRequest));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto (Soft Delete)", description = "Elimina de forma lógica un producto.")
    @ApiResponse(responseCode = "204", description = "Producto eliminado lógicamente exitosamente")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<Void> softDeleteProducto(@Parameter(description = "ID del producto") @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        productosService.softDeleteProducto(id, httpRequest);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(summary = "Restaurar producto", description = "Restaura un producto que fue eliminado lógicamente.")
    @ApiResponse(responseCode = "200", description = "Producto restaurado exitosamente")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    @ApiResponse(responseCode = "409", description = "Producto no está eliminado")
    public ResponseEntity<Productos> restoreProducto(
            @Parameter(description = "ID del producto") @PathVariable UUID id) {
        return ResponseEntity.ok(productosService.restoreProducto(id));
    }

    @DeleteMapping("/{id}/permanente")
    @Operation(summary = "Eliminar producto de forma permanente", description = "Elimina permanentemente un producto de la base de datos.")
    @ApiResponse(responseCode = "204", description = "Producto eliminado permanentemente exitosamente")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<Void> permanentDeleteProducto(
            @Parameter(description = "ID del producto") @PathVariable UUID id) {
        productosService.permanentDeleteProducto(id);
        return ResponseEntity.noContent().build();
    }
}
