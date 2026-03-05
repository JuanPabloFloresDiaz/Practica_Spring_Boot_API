CREATE TABLE ordenes_despacho (
    id BINARY(16) NOT NULL,
    cliente_id BINARY(16) NOT NULL,
    usuario_id BINARY(16) NOT NULL,
    fecha_emision DATETIME NOT NULL,
    estado ENUM('PENDIENTE', 'ENTREGADO', 'CANCELADO') NOT NULL,
    total DECIMAL(12,2) DEFAULT 0.00,
    -- Auditoría
    fecha_creacion DATETIME NOT NULL,
    fecha_modificacion DATETIME NULL,
    fecha_eliminacion DATETIME NULL,
    creado_por VARCHAR(100) NULL,
    modificado_por VARCHAR(100) NULL,
    eliminado_por VARCHAR(100) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_orden_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT fk_orden_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;