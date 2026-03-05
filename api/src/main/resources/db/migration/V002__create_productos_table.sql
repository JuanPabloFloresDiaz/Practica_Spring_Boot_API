CREATE TABLE productos (
    id BINARY(16) NOT NULL,
    sku VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    imagen_url VARCHAR(255) NULL,
    -- Auditoría
    fecha_creacion DATETIME NOT NULL,
    fecha_modificacion DATETIME NULL,
    fecha_eliminacion DATETIME NULL,
    creado_por VARCHAR(100) NULL,
    modificado_por VARCHAR(100) NULL,
    eliminado_por VARCHAR(100) NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;