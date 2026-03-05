```markdown
# Especificaciones de la Base de Datos - Proyecto Zafiro

Este documento detalla la estructura de las 5 tablas principales para la práctica de **Industrias Zafiro**, utilizando **MySQL** como motor de base de datos.

## Estándares del Proyecto

*   **Identificadores:** Todos los `id` principales utilizan el tipo `BINARY(16)` o `VARCHAR(36)` para almacenar UUIDs.
*   **Auditoría:** Todas las tablas principales incluyen campos para rastrear la creación y modificación de registros.
*   **Seguridad:** Las contraseñas se almacenan mediante hashing (BCrypt).

---

## 1. Tabla: `usuarios`
Gestiona el acceso al sistema y la información de perfil.

| Campo | Tipo de Dato | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | UUID (**PK**) | NOT NULL | Identificador único del usuario. |
| `username` | VARCHAR(50) | UNIQUE, NOT NULL | Nombre de usuario para login. |
| `password` | VARCHAR(255) | NOT NULL | Contraseña encriptada con BCrypt. |
| `email` | VARCHAR(100) | UNIQUE, NOT NULL | Correo electrónico de contacto. |
| `imagen_url` | VARCHAR(255) | NULL | URL del objeto almacenado en Minio. |
| `rol` | ENUM | NOT NULL | Roles: `ROLE_ADMIN`, `ROLE_USER`. |
| `activo` | BOOLEAN | DEFAULT TRUE | Estado de la cuenta. |
| **Campos Auditoría** | | | `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion`. |

---

## 2. Tabla: `productos`
Catálogo de productos industriales (escaleras, maquinaria, etc.).

| Campo | Tipo de Dato | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | UUID (**PK**) | NOT NULL | Identificador único del producto. |
| `sku` | VARCHAR(20) | UNIQUE, NOT NULL | Código de referencia único. |
| `nombre` | VARCHAR(100) | NOT NULL | Nombre comercial del producto. |
| `descripcion` | TEXT | NULL | Especificaciones técnicas. |
| `precio` | DECIMAL(10,2) | NOT NULL | Precio unitario de venta. |
| `stock` | INT | DEFAULT 0 | Cantidad disponible en inventario. |
| `imagen_url` | VARCHAR(255) | NULL | URL de la foto del producto en Minio. |
| **Campos Auditoría** | | | `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion`. |

---

## 3. Tabla: `clientes`
Registro de empresas y clientes industriales.

| Campo | Tipo de Dato | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | UUID (**PK**) | NOT NULL | Identificador único del cliente. |
| `nombre_comercial` | VARCHAR(150) | NOT NULL | Nombre de la empresa o cliente. |
| `nrc` | VARCHAR(20) | NULL | Número de Registro de Contribuyente. |
| `contacto_nombre` | VARCHAR(100) | NULL | Persona de contacto. |
| `direccion` | TEXT | NOT NULL | Dirección física para entregas. |
| **Campos Auditoría** | | | `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion`. |

---

## 4. Tabla: `ordenes_despacho`
Cabecera de los movimientos de salida de mercadería.

| Campo | Tipo de Dato | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | UUID (**PK**) | NOT NULL | Identificador único de la orden. |
| `cliente_id` | UUID (**FK**) | NOT NULL | Relación con la tabla `clientes`. |
| `usuario_id` | UUID (**FK**) | NOT NULL | Usuario que registró el despacho. |
| `fecha_emision` | DATETIME | NOT NULL | Fecha y hora de la transacción. |
| `estado` | ENUM | NOT NULL | `PENDIENTE`, `ENTREGADO`, `CANCELADO`. |
| `total` | DECIMAL(12,2) | DEFAULT 0.00 | Suma total de los detalles de la orden. |
| **Campos Auditoría** | | | `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion`. |

---

## 5. Tabla: `detalle_orden`
Desglose de productos por cada orden de despacho.

| Campo | Tipo de Dato | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | UUID (**PK**) | NOT NULL | Identificador único del detalle. |
| `orden_id` | UUID (**FK**) | NOT NULL | Relación con la tabla `ordenes_despacho`. |
| `producto_id` | UUID (**FK**) | NOT NULL | Relación con la tabla `productos`. |
| `cantidad` | INT | NOT NULL | Cantidad de unidades despachadas. |
| `precio_unitario` | DECIMAL(10,2) | NOT NULL | Precio al momento de la venta. |
| `subtotal` | DECIMAL(12,2) | NOT NULL | Cálculo: `cantidad * precio_unitario`. |
| **Campos Auditoría** | | | `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion`. |
```