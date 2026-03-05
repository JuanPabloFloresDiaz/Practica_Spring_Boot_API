package com.zafiro.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zafiro.api.dto.detalleorden.request.DetalleOrdenRequest;
import com.zafiro.api.dto.detalleorden.response.DetalleOrden;
import com.zafiro.api.exception.ResourceNotFoundException;
import com.zafiro.api.mapper.DetalleOrdenMapper;
import com.zafiro.api.repository.DetalleOrdenRepository;
import com.zafiro.api.repository.OrdenesDespachoRepository;
import com.zafiro.api.repository.ProductosRepository;
import com.zafiro.api.security.SecurityUtils;
import com.zafiro.api.model.entity.OrdenesDespacho;
import com.zafiro.api.model.entity.Productos;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Servicio que contiene la lógica de negocio para la gestión de DetalleOrden.
 */
@Service
@Transactional
public class DetalleOrdenService {

    private final DetalleOrdenRepository detalleOrdenRepository;
    private final DetalleOrdenMapper detalleOrdenMapper;
    private final OrdenesDespachoRepository ordenesDespachoRepository;
    private final ProductosRepository productosRepository;

    public DetalleOrdenService(DetalleOrdenRepository detalleOrdenRepository,
            DetalleOrdenMapper detalleOrdenMapper,
            OrdenesDespachoRepository ordenesDespachoRepository,
            ProductosRepository productosRepository) {
        this.detalleOrdenRepository = detalleOrdenRepository;
        this.detalleOrdenMapper = detalleOrdenMapper;
        this.ordenesDespachoRepository = ordenesDespachoRepository;
        this.productosRepository = productosRepository;
    }

    @Transactional(readOnly = true)
    public Page<DetalleOrden> getAllDetalles(Pageable pageable) {
        return detalleOrdenRepository.findAllActive(pageable)
                .map(detalleOrdenMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<DetalleOrden> getDetallesByOrdenId(UUID ordenId) {
        return detalleOrdenRepository.findByOrdenId(ordenId)
                .stream()
                .map(detalleOrdenMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DetalleOrden getDetalleById(UUID id) {
        com.zafiro.api.model.entity.DetalleOrden detalle = detalleOrdenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DetalleOrden", "id", id));

        if (detalle.isDeleted()) {
            throw new ResourceNotFoundException("DetalleOrden", "id", id);
        }

        return detalleOrdenMapper.toResponse(detalle);
    }

    public DetalleOrden createDetalle(DetalleOrdenRequest request, HttpServletRequest httpRequest) {
        OrdenesDespacho orden = ordenesDespachoRepository.findById(request.ordenId())
                .orElseThrow(() -> new ResourceNotFoundException("OrdenesDespacho", "id", request.ordenId()));

        Productos producto = productosRepository.findById(request.productoId())
                .orElseThrow(() -> new ResourceNotFoundException("Productos", "id", request.productoId()));

        com.zafiro.api.model.entity.DetalleOrden detalle = detalleOrdenMapper.toEntity(request);
        detalle.setOrden(orden);
        detalle.setProducto(producto);

        detalle.setCreadoPor(SecurityUtils.getCurrentUsername());
        detalle.setFechaCreacion(LocalDateTime.now());

        com.zafiro.api.model.entity.DetalleOrden savedDetalle = detalleOrdenRepository.save(detalle);

        return detalleOrdenMapper.toResponse(savedDetalle);
    }

    public DetalleOrden updateDetalle(UUID id, DetalleOrdenRequest request, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.DetalleOrden detalle = detalleOrdenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DetalleOrden", "id", id));

        if (detalle.isDeleted()) {
            throw new ResourceNotFoundException("DetalleOrden", "id", id);
        }

        detalleOrdenMapper.updateEntityFromDto(request, detalle);

        if (request.ordenId() != null) {
            OrdenesDespacho orden = ordenesDespachoRepository.findById(request.ordenId())
                    .orElseThrow(() -> new ResourceNotFoundException("OrdenesDespacho", "id", request.ordenId()));
            detalle.setOrden(orden);
        }

        if (request.productoId() != null) {
            Productos producto = productosRepository.findById(request.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Productos", "id", request.productoId()));
            detalle.setProducto(producto);
        }

        detalle.setModificadoPor(SecurityUtils.getCurrentUsername());

        com.zafiro.api.model.entity.DetalleOrden updatedDetalle = detalleOrdenRepository.save(detalle);

        return detalleOrdenMapper.toResponse(updatedDetalle);
    }

    public void softDeleteDetalle(UUID id, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.DetalleOrden detalle = detalleOrdenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DetalleOrden", "id", id));

        if (detalle.isDeleted()) {
            throw new ResourceNotFoundException("DetalleOrden", "id", id);
        }

        detalle.softDelete();
        detalle.setEliminadoPor(SecurityUtils.getCurrentUsername());
        detalleOrdenRepository.save(detalle);
    }

    public DetalleOrden restoreDetalle(UUID id) {
        com.zafiro.api.model.entity.DetalleOrden detalle = detalleOrdenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DetalleOrden", "id", id));

        if (!detalle.isDeleted()) {
            throw new IllegalStateException("El detalle con ID " + id + " no está eliminado");
        }

        detalle.restore();
        detalle.setEliminadoPor(null);
        com.zafiro.api.model.entity.DetalleOrden restoredDetalle = detalleOrdenRepository.save(detalle);
        return detalleOrdenMapper.toResponse(restoredDetalle);
    }

    public void permanentDeleteDetalle(UUID id) {
        com.zafiro.api.model.entity.DetalleOrden detalle = detalleOrdenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DetalleOrden", "id", id));

        detalleOrdenRepository.delete(detalle);
    }
}
