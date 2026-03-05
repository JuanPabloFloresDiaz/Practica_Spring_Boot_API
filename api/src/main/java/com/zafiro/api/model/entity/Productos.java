package com.zafiro.api.model.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa un producto del sistema.
 */
@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Productos extends BaseEntity {

    // Atributos de la entidad Productos
    // SKU del producto (Código único de identificación del producto)
    @Column(unique = true, nullable = false, length = 20)
    private String sku;

    // Nombre del producto
    @Column(nullable = false, length = 100)
    private String nombre;

    // Descripción del producto
    @Column(nullable = false, length = 255)
    private String descripcion;

    // Precio del producto
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    // Stock del producto
    @Column(nullable = false)
    private Integer stock;

    // URL de la imagen del producto en el bucket de MinIO
    @Column(name = "imagen_url", length = 255)
    private String imagenUrl;

}
