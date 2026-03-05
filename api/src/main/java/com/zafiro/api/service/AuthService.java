package com.zafiro.api.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zafiro.api.dto.auth.request.LoginRequest;
import com.zafiro.api.dto.auth.request.RegisterRequest;
import com.zafiro.api.dto.auth.response.AuthResponse;
import com.zafiro.api.dto.usuarios.request.UsuariosRequest;
import com.zafiro.api.dto.usuarios.response.Usuarios;
import com.zafiro.api.exception.ResourceNotFoundException;
import com.zafiro.api.model.enums.Rol;
import com.zafiro.api.repository.UsuariosRepository;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Servicio para la lógica de autenticación (Login y Register).
 */
@Service
@Transactional
public class AuthService {

    private final UsuariosRepository usuariosRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UsuariosService usuariosService;

    public AuthService(UsuariosRepository usuariosRepository, JwtService jwtService, PasswordEncoder passwordEncoder,
            UsuariosService usuariosService) {
        this.usuariosRepository = usuariosRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.usuariosService = usuariosService;
    }

    /**
     * Autentica un usuario y genera un token JWT.
     */
    public AuthResponse login(LoginRequest request) {
        com.zafiro.api.model.entity.Usuarios usuario = usuariosRepository
                .findByUsernameAndFechaEliminacionIsNull(request.username())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "username", request.username()));

        if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
            throw new IllegalArgumentException("Contraseña incorrecta");
        }

        if (!usuario.getActivo()) {
            throw new IllegalStateException("El usuario está inactivo");
        }

        String token = jwtService.generateToken(usuario);

        return new AuthResponse(token, usuario.getUsername(), usuario.getRol().name());
    }

    /**
     * Registra un nuevo usuario en el sistema.
     */
    public AuthResponse register(RegisterRequest request, HttpServletRequest httpRequest) {
        UsuariosRequest newUsuarioRequest = new UsuariosRequest(
                request.username(),
                request.password(), // Se encriptará en el UsuariosService
                request.email(),
                null, // imagenUrl
                Rol.ROLE_USER, // Rol por defecto
                true // activo por defecto
        );

        Usuarios createdUsuario = usuariosService.createUsuario(newUsuarioRequest, httpRequest);

        com.zafiro.api.model.entity.Usuarios modelUsuario = usuariosRepository.findById(createdUsuario.id())
                .orElseThrow();
        String token = jwtService.generateToken(modelUsuario);

        return new AuthResponse(token, modelUsuario.getUsername(), createdUsuario.rol());
    }
}
