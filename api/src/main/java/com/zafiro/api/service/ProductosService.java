package com.zafiro.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zafiro.api.dto.productos.request.ProductosRequest;
import com.zafiro.api.dto.productos.response.Productos;
import com.zafiro.api.dto.productos.response.ProductosSelectResponse;
import com.zafiro.api.exception.DuplicateResourceException;
import com.zafiro.api.exception.ResourceNotFoundException;
import com.zafiro.api.mapper.ProductosMapper;
import com.zafiro.api.repository.ProductosRepository;
import com.zafiro.api.security.SecurityUtils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Servicio que contiene la lógica de negocio para la gestión de Productos.
 */
@Service
@Transactional
public class ProductosService {

    private final ProductosRepository productosRepository;
    private final ProductosMapper productosMapper;

    public ProductosService(ProductosRepository productosRepository, ProductosMapper productosMapper) {
        this.productosRepository = productosRepository;
        this.productosMapper = productosMapper;
    }

    @Transactional(readOnly = true)
    public Page<Productos> getAllProductos(Pageable pageable) {
        return productosRepository.findAllActive(pageable)
                .map(productosMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ProductosSelectResponse> getAllProductosForSelect() {
        return productosRepository.findAllActiveWithStock()
                .stream()
                .map(producto -> new ProductosSelectResponse(producto.getId(), producto.getSku(), producto.getNombre(),
                        producto.getPrecio()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<Productos> getAllDeletedProductos(Pageable pageable) {
        return productosRepository.findAllDeleted(pageable)
                .map(productosMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Productos getProductoById(UUID id) {
        com.zafiro.api.model.entity.Productos producto = productosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        if (producto.isDeleted()) {
            throw new ResourceNotFoundException("Producto", "id", id);
        }

        return productosMapper.toResponse(producto);
    }

    public Productos createProducto(ProductosRequest request, HttpServletRequest httpRequest) {
        if (productosRepository.existsBySkuAndIdNot(request.sku(), null)) {
            throw new DuplicateResourceException("Producto", "sku", request.sku());
        }

        com.zafiro.api.model.entity.Productos producto = productosMapper.toEntity(request);

        producto.setCreadoPor(SecurityUtils.getCurrentUsername());
        producto.setFechaCreacion(LocalDateTime.now());

        com.zafiro.api.model.entity.Productos savedProducto = productosRepository.save(producto);

        return productosMapper.toResponse(savedProducto);
    }

    public Productos updateProducto(UUID id, ProductosRequest request, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.Productos producto = productosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        if (producto.isDeleted()) {
            throw new ResourceNotFoundException("Producto", "id", id);
        }

        if (request.sku() != null && !request.sku().equals(producto.getSku())) {
            if (productosRepository.existsBySkuAndIdNot(request.sku(), id)) {
                throw new DuplicateResourceException("Producto", "sku", request.sku());
            }
        }

        productosMapper.updateEntityFromDto(request, producto);
        producto.setModificadoPor(SecurityUtils.getCurrentUsername());

        com.zafiro.api.model.entity.Productos updatedProducto = productosRepository.save(producto);

        return productosMapper.toResponse(updatedProducto);
    }

    public void softDeleteProducto(UUID id, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.Productos producto = productosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        if (producto.isDeleted()) {
            throw new ResourceNotFoundException("Producto", "id", id);
        }

        producto.softDelete();
        producto.setEliminadoPor(SecurityUtils.getCurrentUsername());
        productosRepository.save(producto);
    }

    public Productos restoreProducto(UUID id) {
        com.zafiro.api.model.entity.Productos producto = productosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        if (!producto.isDeleted()) {
            throw new IllegalStateException("El producto con ID " + id + " no está eliminado");
        }

        producto.restore();
        producto.setEliminadoPor(null);
        com.zafiro.api.model.entity.Productos restoredProducto = productosRepository.save(producto);
        return productosMapper.toResponse(restoredProducto);
    }

    public void permanentDeleteProducto(UUID id) {
        com.zafiro.api.model.entity.Productos producto = productosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        productosRepository.delete(producto);
    }
}
