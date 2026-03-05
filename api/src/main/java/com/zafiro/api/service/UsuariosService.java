package com.zafiro.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zafiro.api.dto.usuarios.request.UsuariosRequest;
import com.zafiro.api.dto.usuarios.response.Usuarios;
import com.zafiro.api.dto.usuarios.response.UsuariosSelectResponse;
import com.zafiro.api.exception.DuplicateResourceException;
import com.zafiro.api.exception.ResourceNotFoundException;
import com.zafiro.api.mapper.UsuariosMapper;
import com.zafiro.api.repository.UsuariosRepository;
import com.zafiro.api.security.SecurityUtils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Servicio que contiene la lógica de negocio para la gestión de Usuarios.
 */
@Service
@Transactional
public class UsuariosService {

    private final UsuariosRepository usuariosRepository;
    private final UsuariosMapper usuariosMapper;
    private final PasswordEncoder passwordEncoder;

    public UsuariosService(UsuariosRepository usuariosRepository, UsuariosMapper usuariosMapper,
            PasswordEncoder passwordEncoder) {
        this.usuariosRepository = usuariosRepository;
        this.usuariosMapper = usuariosMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<Usuarios> getAllUsuarios(Pageable pageable) {
        return usuariosRepository.findAllActive(pageable)
                .map(usuariosMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<UsuariosSelectResponse> getAllUsuariosForSelect() {
        return usuariosRepository.findAllActiveForSelect()
                .stream()
                .map(usuario -> new UsuariosSelectResponse(usuario.getId(), usuario.getUsername()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<Usuarios> getAllDeletedUsuarios(Pageable pageable) {
        return usuariosRepository.findAllDeleted(pageable)
                .map(usuariosMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Usuarios getUsuarioById(UUID id) {
        com.zafiro.api.model.entity.Usuarios usuario = usuariosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        if (usuario.isDeleted()) {
            throw new ResourceNotFoundException("Usuario", "id", id);
        }

        return usuariosMapper.toResponse(usuario);
    }

    public Usuarios createUsuario(UsuariosRequest request, HttpServletRequest httpRequest) {
        if (usuariosRepository.existsByUsernameOrEmailAndIdNot(request.username(), request.email(), null)) {
            throw new DuplicateResourceException("Usuario", "username o email",
                    request.username() + " / " + request.email());
        }

        com.zafiro.api.model.entity.Usuarios usuario = usuariosMapper.toEntity(request);

        // Encriptar contraseña
        usuario.setPassword(passwordEncoder.encode(request.password()));

        usuario.setCreadoPor(SecurityUtils.getCurrentUsername());
        usuario.setFechaCreacion(LocalDateTime.now());

        com.zafiro.api.model.entity.Usuarios savedUsuario = usuariosRepository.save(usuario);

        return usuariosMapper.toResponse(savedUsuario);
    }

    public Usuarios updateUsuario(UUID id, UsuariosRequest request, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.Usuarios usuario = usuariosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        if (usuario.isDeleted()) {
            throw new ResourceNotFoundException("Usuario", "id", id);
        }

        if ((request.username() != null && !request.username().equals(usuario.getUsername())) ||
                (request.email() != null && !request.email().equals(usuario.getEmail()))) {
            if (usuariosRepository.existsByUsernameOrEmailAndIdNot(request.username(), request.email(), id)) {
                throw new DuplicateResourceException("Usuario", "username o email",
                        request.username() + " / " + request.email());
            }
        }

        boolean updatePassword = request.password() != null && !request.password().trim().isEmpty();

        usuariosMapper.updateEntityFromDto(request, usuario);

        if (updatePassword) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }

        usuario.setModificadoPor(SecurityUtils.getCurrentUsername());

        com.zafiro.api.model.entity.Usuarios updatedUsuario = usuariosRepository.save(usuario);

        return usuariosMapper.toResponse(updatedUsuario);
    }

    public void softDeleteUsuario(UUID id, HttpServletRequest httpRequest) {
        com.zafiro.api.model.entity.Usuarios usuario = usuariosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        if (usuario.isDeleted()) {
            throw new ResourceNotFoundException("Usuario", "id", id);
        }

        usuario.softDelete();
        usuario.setEliminadoPor(SecurityUtils.getCurrentUsername());
        usuariosRepository.save(usuario);
    }

    public Usuarios restoreUsuario(UUID id) {
        com.zafiro.api.model.entity.Usuarios usuario = usuariosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        if (!usuario.isDeleted()) {
            throw new IllegalStateException("El usuario con ID " + id + " no está eliminado");
        }

        usuario.restore();
        usuario.setEliminadoPor(null);
        com.zafiro.api.model.entity.Usuarios restoredUsuario = usuariosRepository.save(usuario);
        return usuariosMapper.toResponse(restoredUsuario);
    }

    public void permanentDeleteUsuario(UUID id) {
        com.zafiro.api.model.entity.Usuarios usuario = usuariosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        usuariosRepository.delete(usuario);
    }
}
