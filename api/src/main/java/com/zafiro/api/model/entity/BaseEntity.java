package com.zafiro.api.model.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad base que contiene campos comunes para auditoría y borrado lógico.
 * Implementa el principio DRY evitando repetir estos campos en cada entidad.
 * Sigue el principio SOLID (SRP) al tener una sola responsabilidad: proveer
 * funcionalidad de auditoría.
 */
@MappedSuperclass
@Getter
@Setter
@EntityListeners(AuditingEntityListener.class)
@SQLRestriction("fecha_eliminacion IS NULL")
public abstract class BaseEntity {

    /**
     * Identificador único de la entidad.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    /**
     * Fecha en la que se creó la entidad.
     */
    @CreatedDate
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Fecha en la que se modificó la entidad.
     */
    @LastModifiedDate
    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    /**
     * Fecha en la que se eliminó la entidad.
     */
    @Column(name = "fecha_eliminacion")
    private LocalDateTime fechaEliminacion;

    /**
     * Usuario que creó la entidad.
     */
    @Column(name = "creado_por", updatable = false)
    private String creadoPor;

    /**
     * Usuario que modificó la entidad.
     */
    @Column(name = "modificado_por")
    private String modificadoPor;

    /**
     * Usuario que eliminó la entidad.
     */
    @Column(name = "eliminado_por")
    private String eliminadoPor;

    /**
     * Realiza un borrado lógico estableciendo la fecha de eliminación.
     * Implementa el principio KISS manteniendo la lógica simple.
     */
    public void softDelete() {
        this.fechaEliminacion = LocalDateTime.now();
    }

    /**
     * Verifica si la entidad ha sido borrada lógicamente.
     * 
     * @return true si la entidad está marcada como eliminada
     */
    public boolean isDeleted() {
        return this.fechaEliminacion != null;
    }

    /**
     * Restaura una entidad borrada lógicamente.
     */
    public void restore() {
        this.fechaEliminacion = null;
    }
}
