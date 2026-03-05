CREATE TABLE usuarios (
    id BINARY(16) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    imagen_url VARCHAR(255) NULL,
    rol ENUM('ROLE_ADMIN', 'ROLE_USER') NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    -- Auditoría
    fecha_creacion DATETIME NOT NULL,
    fecha_modificacion DATETIME NULL,
    fecha_eliminacion DATETIME NULL,
    creado_por VARCHAR(100) NULL,
    modificado_por VARCHAR(100) NULL,
    eliminado_por VARCHAR(100) NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;