package com.zafiro.api.service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zafiro.api.dto.ordenesdespacho.request.OrdenesDespachoRequest;
import com.zafiro.api.dto.ordenesdespacho.response.OrdenDespacho;
import com.zafiro.api.exception.ResourceNotFoundException;
import com.zafiro.api.mapper.OrdenesDespachoMapper;
import com.zafiro.api.repository.ClientesRepository;
import com.zafiro.api.repository.OrdenesDespachoRepository;
import com.zafiro.api.repository.UsuariosRepository;
import com.zafiro.api.security.SecurityUtils;
import com.zafiro.api.model.entity.Clientes;
import com.zafiro.api.model.entity.Usuarios;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Servicio que contiene la lógica de negocio para la gestión de
 * OrdenesDespacho.
 */
@Service
@Transactional
public class OrdenesDespachoService {

    private final OrdenesDespachoRepository ordenesDespachoRepository;
    private final OrdenesDespachoMapper ordenesDespachoMapper;
    private final ClientesRepository clientesRepository;
    private final UsuariosRepository usuariosRepository;

    public OrdenesDespachoService(OrdenesDespachoRepository ordenesDespachoRepository,
            OrdenesDespachoMapper ordenesDespachoMapper,
            ClientesRepository clientesRepository,
            UsuariosRepository usuariosRepository) {
        this.ordenesDespachoRepository = ordenesDespachoRepository;
        this.ordenesDespachoMapper = ordenesDespachoMapper;
        this.clientesRepository = clientesRepository;
        this.usuariosRepository = usuariosRepository;
    }

    @Transactional(readOnly = true)
    public Page<OrdenDespacho> getAllOrdenesDespacho(Pageable pageable) {
        return ordenesDespachoRepository.findAllActive(pageable)
                .map(ordenesDespachoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<OrdenDespacho> getAllDeletedOrdenesDespacho(Pageable pageable) {
        return ordenesDespachoRepository.findAllDeleted(pageable)
                .map(ordenesDespachoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getEstadisticas() {
        return ordenesDespachoRepository.countByEstado().stream()
                .collect(Collectors.toMap(
                        result -> result[0].toString(),
                        result -> ((Number) result[1]).longValue()));
    }

    @Transactional(readOnly = true)
    public OrdenDespacho getOrdenDespachoById(UUID id) {
        com.zafiro.api.model.entity.OrdenesDespacho orden = ordenesDespachoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrdenDespacho", "id", id));

        if (orden.isDeleted()) {
            throw new ResourceNotFoundException("OrdenDespacho", "id", id);
        }

        return ordenesDespachoMapper.toResponse(orden);
    }

    public OrdenDespacho createOrdenDespacho(OrdenesDespachoRequest request, HttpServletRequest httpRequest) {
        Clientes cliente = clientesRepository.findById(request.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", request.clienteId()));

        Usuarios usuario = usuariosRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", request.usuarioId()));

        com.zafiro.api.model.entity.OrdenesDespacho orden = ordenesDespachoMapper.toEntity(request);
        orden.setCliente(cliente);
        orden.setUsuario(usuario);

        orden.setCreadoPor(SecurityUtils.getCurrentUsername());
        orden.setFechaCreacion(LocalDateTime.now());

        com.zafiro.api.model.entity.OrdenesDespacho savedOrden = ordenesDespachoRepository.save(orden);

        return ordenesDespachoMapper.toResponse(savedOrden);
    }

    public OrdenDespacho updateOrdenDespacho(UUID id, OrdenesDespachoRequest request, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.OrdenesDespacho orden = ordenesDespachoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrdenDespacho", "id", id));

        if (orden.isDeleted()) {
            throw new ResourceNotFoundException("OrdenDespacho", "id", id);
        }

        ordenesDespachoMapper.updateEntityFromDto(request, orden);

        if (request.clienteId() != null) {
            Clientes cliente = clientesRepository.findById(request.clienteId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", request.clienteId()));
            orden.setCliente(cliente);
        }

        if (request.usuarioId() != null) {
            Usuarios usuario = usuariosRepository.findById(request.usuarioId())
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", request.usuarioId()));
            orden.setUsuario(usuario);
        }

        orden.setModificadoPor(SecurityUtils.getCurrentUsername());

        com.zafiro.api.model.entity.OrdenesDespacho updatedOrden = ordenesDespachoRepository.save(orden);

        return ordenesDespachoMapper.toResponse(updatedOrden);
    }

    public void softDeleteOrdenDespacho(UUID id, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.OrdenesDespacho orden = ordenesDespachoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrdenDespacho", "id", id));

        if (orden.isDeleted()) {
            throw new ResourceNotFoundException("OrdenDespacho", "id", id);
        }

        orden.softDelete();
        orden.setEliminadoPor(SecurityUtils.getCurrentUsername());
        ordenesDespachoRepository.save(orden);
    }

    public OrdenDespacho restoreOrdenDespacho(UUID id) {
        com.zafiro.api.model.entity.OrdenesDespacho orden = ordenesDespachoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrdenDespacho", "id", id));

        if (!orden.isDeleted()) {
            throw new IllegalStateException("La orden con ID " + id + " no está eliminada");
        }

        orden.restore();
        orden.setEliminadoPor(null);
        com.zafiro.api.model.entity.OrdenesDespacho restoredOrden = ordenesDespachoRepository.save(orden);
        return ordenesDespachoMapper.toResponse(restoredOrden);
    }

    public void permanentDeleteOrdenDespacho(UUID id) {
        com.zafiro.api.model.entity.OrdenesDespacho orden = ordenesDespachoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrdenDespacho", "id", id));

        ordenesDespachoRepository.delete(orden);
    }
}
