package com.zafiro.api.model.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa el detalle de una orden de despacho del sistema.
 */
@Entity
@Table(name = "detalle_orden")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleOrden extends BaseEntity {

    // Atributos de la entidad DetalleOrden
    // Orden de despacho asociada al detalle
    @ManyToOne
    @JoinColumn(name = "orden_id", nullable = false)
    private OrdenesDespacho orden;

    // Producto asociado al detalle
    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    private Productos producto;

    // Cantidad del producto en la orden de despacho
    @Column(nullable = false)
    private Integer cantidad;

    // Precio unitario del producto en la orden de despacho
    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    // Subtotal del detalle de la orden de despacho
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

}
