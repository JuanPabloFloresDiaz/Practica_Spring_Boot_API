# Sistema de Gestión de Despachos e Inventario - Industrias Zafiro (Práctica Técnica)

Este proyecto representa una práctica técnica de desarrollo backend y frontend, simulando un sistema para **Industrias Zafiro**. El objetivo es demostrar competencias en el desarrollo de una aplicación web completa, integrando persistencia de datos, seguridad, gestión de archivos en la nube y generación de reportes, alineándose con los requisitos de la oferta de trabajo para Desarrollador Java Junior.

## 📖 Descripción del Proyecto

El sistema permitirá gestionar el ciclo de vida de los despachos de productos industriales (como escaleras y equipos) fabricados por Industrias Zafiro. Los usuarios autenticados podrán administrar productos, clientes y generar órdenes de despacho, con la capacidad de adjuntar imágenes a productos y usuarios, y generar facturas o reportes de órdenes en formatos PDF y Excel.

## 🛠️ Tecnologías y Herramientas

### Backend (API)
* **Java 17**
* **Spring Boot**
* **Spring Security & JWT**: Implementación de autenticación y autorización segura basada en tokens.
* **Spring Data JPA**: Para la persistencia de datos.
* **MySQL**: Base de datos relacional.
* **SpringDoc OpenAPI (Swagger UI)**: Documentación automática de la API interactiva.
* **Flyway**: Gestión de migraciones de base de datos.
* **Lombok**: Reducción de código repetitivo y validaciones.
* **MapStruct**: Mapeo eficiente entre entidades y DTOs.
* **AWS SDK for Java (compatible con Minio)**: Para la gestión de carga de imágenes a un almacenamiento compatible con S3 (Minio) y guardado de URLs en la base de datos.

### Frontend (Vistas)
* **Thymeleaf**: Motor de plantillas del lado del servidor para renderizar las vistas.
* **JavaScript (vainilla)**: Para la interactividad dinámica en el cliente y manipulación del DOM.
* **(Opcional: Tailwind CSS/Flowbite)**: Para el diseño de interfaz de usuario.

### Generación de Reportes
* **Apache POI**: Para la generación de reportes de órdenes de despacho en formato Excel (.xlsx).
* **iText**: Para la generación de facturas y comprobantes de órdenes en formato PDF.

### Infraestructura y Despliegue
* **Docker & Docker Compose**: Para la orquestación y despliegue de la API, la base de datos MySQL y la instancia de Minio.

## 🗄️ Modelo de Datos (MySQL)

El sistema utiliza UUIDs para los identificadores y campos de auditoría para rastrear la creación y modificación de registros. Se definen las siguientes 5 tablas base:

| Tabla | Descripción | Campos Clave (UUID, Auditoría) | Características Especiales |
| :--- | :--- | :--- | :--- |
| **`usuarios`** | Gestión de usuarios del sistema y sus roles para seguridad. | `id` (UUID), `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion`| Almacena URL de imagen de perfil (Minio). Contraseña encriptada. |
| **`productos`**| Inventario de productos fabricados o distribuidos. | `id` (UUID), `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion` | Almacena URL de imagen del producto (Minio). Campo `sku` único. |
| **`clientes`** | Registro de clientes industriales (B2B). | `id` (UUID), `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion` | Incluye NRC/NIT para facturación. |
| **`ordenes_despacho`** | Cabecera de las órdenes de salida de mercadería. | `id` (UUID), `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion` | Relaciona Cliente y Usuario que despacha. Campos de estado (ej: PENDIENTE, ENTREGADO). |
| **`detalle_orden`** | Líneas de detalle con productos y cantidades por orden. | `id` (UUID), `creado_por`, `fecha_creacion`, `modificado_por`, `fecha_modificacion`, `fecha_eliminacion` | Relaciona Orden y Producto. Calcula subtotal (`cantidad * precio_unitario`). |

## 🚀 Despliegue con Docker Compose

Este proyecto utiliza Docker Compose para simplificar el despliegue de todo el entorno necesario. Asegúrate de tener Docker instalado y ejecutándose.

**Requisitos Previos:**
* Docker Desktop o Docker Engine.
* Docker Compose v2+.

**Pasos para desplegar:**

1.  **Clonar el repositorio:** `git clone https://github.com/tu-usuario/zafiro-despachos-practica.git`
2.  **Navegar al directorio:** `cd zafiro-despachos-practica`
3.  **Ejecutar Docker Compose:** `docker-compose up -d`

**Servicios desplegados:**

* **zafiro-api**: La aplicación Spring Boot (disponible en `http://localhost:8080`).
* **zafiro-db**: Base de datos MySQL.
* **zafiro-minio**: Almacenamiento compatible con S3 para imágenes (consola disponible en `http://localhost:9001`).

*Consulta el archivo `docker-compose.yml` para detalles sobre puertos, volúmenes y variables de entorno.*

## 📈 Funcionalidades Clave Implementadas

* **Autenticación y Autorización**: Registro e inicio de sesión seguro con JWT. Roles de usuario (ej: ADMIN, OPERADOR) gestionados con Spring Security.
* **Gestión CRUD**: Operaciones completas para Usuarios, Productos y Clientes.
* **Carga de Imágenes a S3 (Minio)**: Al subir una imagen de producto o usuario, esta se guarda en Minio y su URL se almacena en la base de datos MySQL.
* **Proceso de Orden de Despacho**: Flujo completo para crear una orden, agregar productos, seleccionar cliente y gestionar su estado.
* **Generación de Factura PDF**: Botón para generar una factura profesional en PDF de una orden de despacho utilizando iText.
* **Reporte de Órdenes Excel**: Botón para exportar un listado detallado de órdenes en formato Excel utilizando Apache POI.
* **Documentación de API con Swagger**: Acceso a la interfaz de Swagger UI en `http://localhost:8080/swagger-ui.html`.

---
*Este proyecto es parte de una práctica personal para aplicar conocimientos técnicos relevantes para la industria.*

```markdown
## 📂 Estructura del Proyecto

### 🏗️ Backend (`src/main/java`)
*   **config**: Configuraciones de Security (JWT), MinIO y OpenAPI (Swagger).
*   **controller**:
    *   **api**: Controladores `@RestController` para integración con frontend o externos (JSON).
    *   **view**: Controladores `@Controller` para renderizado de vistas Thymeleaf.
*   **dto**: Objetos de transferencia de datos para desacoplar la API de las entidades.
*   **exception**: Manejo global de excepciones mediante `@ControllerAdvice`.
*   **mapper**: Interfaces de MapStruct para conversión entre Entidades y DTOs.
*   **model**:
    *   **entity**: Clases `@Entity` (Usuario, Producto, etc.) con campos de auditoría.
    *   **enums**: Definiciones de estados de órdenes y roles de usuario.
*   **repository**: Interfaces de Spring Data JPA para el acceso a datos.
*   **service**: Lógica de negocio, integración con MinIO y generación de reportes (Apache POI / iText).

### 🎨 Recursos (`src/main/resources`)
*   **db/migration**: Versionamiento de base de datos con scripts SQL de Flyway.
*   **static**: Recursos estáticos como CSS (Flowbite), JavaScript (app.js) e imágenes.
*   **templates**: Motor de plantillas Thymeleaf organizado por módulos:
    *   **layout**: Contiene `main.html` con fragmentos reutilizables (`th:fragment`) para Navbar y Footer.
    *   **módulos**: Carpetas específicas (`productos`, `clientes`, `ordenes`) con sus respectivos listados y formularios.
    *   **auth**: Vistas para el flujo de inicio de sesión y registro.
```