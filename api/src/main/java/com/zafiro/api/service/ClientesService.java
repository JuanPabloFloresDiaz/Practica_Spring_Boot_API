package com.zafiro.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zafiro.api.dto.clientes.request.ClientesRequest;
import com.zafiro.api.dto.clientes.response.Clientes;
import com.zafiro.api.dto.clientes.response.ClientesSelectResponse;
import com.zafiro.api.exception.DuplicateResourceException;
import com.zafiro.api.exception.ResourceNotFoundException;
import com.zafiro.api.mapper.ClientesMapper;
import com.zafiro.api.repository.ClientesRepository;
import com.zafiro.api.security.SecurityUtils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Servicio que contiene la lógica de negocio para la gestión de Clientes.
 */
@Service
@Transactional
public class ClientesService {

    private final ClientesRepository clientesRepository;
    private final ClientesMapper clientesMapper;

    public ClientesService(ClientesRepository clientesRepository, ClientesMapper clientesMapper) {
        this.clientesRepository = clientesRepository;
        this.clientesMapper = clientesMapper;
    }

    @Transactional(readOnly = true)
    public Page<Clientes> getAllClientes(Pageable pageable) {
        return clientesRepository.findAllActive(pageable)
                .map(clientesMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ClientesSelectResponse> getAllClientesForSelect() {
        return clientesRepository.findAllActiveForSelect()
                .stream()
                .map(cliente -> new ClientesSelectResponse(cliente.getId(), cliente.getNombreComercial()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<Clientes> getAllDeletedClientes(Pageable pageable) {
        return clientesRepository.findAllDeleted(pageable)
                .map(clientesMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Clientes getClienteById(UUID id) {
        com.zafiro.api.model.entity.Clientes cliente = clientesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));

        if (cliente.isDeleted()) {
            throw new ResourceNotFoundException("Cliente", "id", id);
        }

        return clientesMapper.toResponse(cliente);
    }

    public Clientes createCliente(ClientesRequest request, HttpServletRequest httpRequest) {
        if (request.nrc() != null && !request.nrc().trim().isEmpty()
                && clientesRepository.existsByNrcAndIdNot(request.nrc(), null)) {
            throw new DuplicateResourceException("Cliente", "nrc", request.nrc());
        }

        com.zafiro.api.model.entity.Clientes cliente = clientesMapper.toEntity(request);

        // Simular info de auditoría basica ya que no hay Spring Security completo aún
        // para el auditor aware real
        cliente.setCreadoPor(SecurityUtils.getCurrentUsername());
        cliente.setFechaCreacion(LocalDateTime.now());

        com.zafiro.api.model.entity.Clientes savedCliente = clientesRepository.save(cliente);

        return clientesMapper.toResponse(savedCliente);
    }

    public Clientes updateCliente(UUID id, ClientesRequest request, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.Clientes cliente = clientesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));

        if (cliente.isDeleted()) {
            throw new ResourceNotFoundException("Cliente", "id", id);
        }

        if (request.nrc() != null && !request.nrc().trim().isEmpty() && !request.nrc().equals(cliente.getNrc())) {
            if (clientesRepository.existsByNrcAndIdNot(request.nrc(), id)) {
                throw new DuplicateResourceException("Cliente", "nrc", request.nrc());
            }
        }

        clientesMapper.updateEntityFromDto(request, cliente);
        cliente.setModificadoPor(SecurityUtils.getCurrentUsername());

        com.zafiro.api.model.entity.Clientes updatedCliente = clientesRepository.save(cliente);

        return clientesMapper.toResponse(updatedCliente);
    }

    public void softDeleteCliente(UUID id, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.Clientes cliente = clientesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));

        if (cliente.isDeleted()) {
            throw new ResourceNotFoundException("Cliente", "id", id);
        }

        cliente.softDelete();
        cliente.setEliminadoPor(SecurityUtils.getCurrentUsername());
        clientesRepository.save(cliente);
    }

    public Clientes restoreCliente(UUID id) {
        com.zafiro.api.model.entity.Clientes cliente = clientesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));

        if (!cliente.isDeleted()) {
            throw new IllegalStateException("El cliente con ID " + id + " no está eliminado");
        }

        cliente.restore();
        cliente.setEliminadoPor(null);
        com.zafiro.api.model.entity.Clientes restoredCliente = clientesRepository.save(cliente);
        return clientesMapper.toResponse(restoredCliente);
    }

    public void permanentDeleteCliente(UUID id) {
        com.zafiro.api.model.entity.Clientes cliente = clientesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));

        clientesRepository.delete(cliente);
    }
}
