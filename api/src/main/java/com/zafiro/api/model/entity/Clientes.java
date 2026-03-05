package com.zafiro.api.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa un cliente del sistema.
 */
@Entity
@Table(name = "clientes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Clientes extends BaseEntity {

    // Atributos de la entidad Clientes
    // Nombre comercial del cliente
    @Column(name = "nombre_comercial", nullable = false, length = 150)
    private String nombreComercial;

    // NRC del cliente (Número de Registro de Contribuyentes)
    @Column(length = 20)
    private String nrc;

    // Nombre del contacto del cliente
    @Column(name = "contacto_nombre", length = 100)
    private String contactoNombre;

    // Dirección del cliente
    @Column(nullable = false)
    private String direccion;

}
