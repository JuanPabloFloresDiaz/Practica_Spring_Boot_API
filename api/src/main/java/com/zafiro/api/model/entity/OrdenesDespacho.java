package com.zafiro.api.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.zafiro.api.model.enums.Estado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa una orden de despacho del sistema.
 */
@Entity
@Table(name = "ordenes_despacho")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdenesDespacho extends BaseEntity {

    // Atributos de la entidad OrdenesDespacho
    // Cliente asociado a la orden de despacho
    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Clientes cliente;

    // Usuario asociado a la orden de despacho
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuarios usuario;

    // Fecha de emisión de la orden de despacho
    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    // Estado de la orden de despacho
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado;

    // Total de la orden de despacho
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

}
