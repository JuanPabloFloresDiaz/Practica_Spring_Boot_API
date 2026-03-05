CREATE TABLE detalle_orden (
    id BINARY(16) NOT NULL,
    orden_id BINARY(16) NOT NULL,
    producto_id BINARY(16) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    -- Auditoría
    fecha_creacion DATETIME NOT NULL,
    fecha_modificacion DATETIME NULL,
    fecha_eliminacion DATETIME NULL,
    creado_por VARCHAR(100) NULL,
    modificado_por VARCHAR(100) NULL,
    eliminado_por VARCHAR(100) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_detalle_orden FOREIGN KEY (orden_id) REFERENCES ordenes_despacho(id),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;