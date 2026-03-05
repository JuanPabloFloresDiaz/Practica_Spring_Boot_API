CREATE TABLE clientes (
    id BINARY(16) NOT NULL,
    nombre_comercial VARCHAR(150) NOT NULL,
    nrc VARCHAR(20) NULL,
    contacto_nombre VARCHAR(100) NULL,
    direccion TEXT NOT NULL,
    -- Auditoría
    fecha_creacion DATETIME NOT NULL,
    fecha_modificacion DATETIME NULL,
    fecha_eliminacion DATETIME NULL,
    creado_por VARCHAR(100) NULL,
    modificado_por VARCHAR(100) NULL,
    eliminado_por VARCHAR(100) NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;