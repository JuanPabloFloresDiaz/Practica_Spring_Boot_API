package com.zafiro.api.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.zafiro.api.model.enums.Rol;

/**
 * Entidad que representa un usuario del sistema.
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuarios extends BaseEntity {
    // Atributos de la entidad Usuarios
    // Nombre del usuario
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    // Contraseña del usuario
    @Column(nullable = false, length = 255)
    private String password;

    // Email del usuario
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    // URL de la imagen del usuario en el bucket de MinIO
    @Column(name = "imagen_url", length = 255)
    private String imagenUrl;

    // Rol del usuario
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    // Estado del usuario
    @Column(nullable = false)
    private Boolean activo;

}
