# Llave Maestra · Backend API (`api/`)

API REST desarrollada con Spring Boot para la gestión de herramientas, clientes, alquileres y reportes de **Llave Maestra**.

## Tecnologías

- Java 17+ (verificado con JDK 21)
- Spring Boot `4.0.8` (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-validation`)
- PostgreSQL (y H2 en memoria para pruebas automáticas)
- JWT con `jjwt` (`0.12.6`)
- Documentación OpenAPI / Swagger (`springdoc-openapi-starter-webmvc-ui` `3.0.3`)

## Estructura principal (`src/main/java/com/devsenior/llavemaestra/`)

- `config/`: `SecurityConfig`, `JwtFilter`, `OpenApiConfig` y `DataInitializer` (datos iniciales).
- `controller/`: `AuthController`, `HerramientaController`, `AlquilerController`, `UsuarioController`, `ReporteController`.
- `service/` y `service/impl/`: interfaces de negocio y sus implementaciones (`@Service`).
- `repository/`: repositorios Spring Data JPA (`UsuarioRepository`, `HerramientaRepository`, `AlquilerRepository`).
- `model/`: entidades JPA y enums (`Usuario`, `Herramienta`, `Alquiler`, `Rol`, `Permiso`, `CategoriaHerramienta`, `EstadoAlquiler`).
- `dto/`: registros de entrada y salida sin exposición de contraseñas.
- `exception/`: excepciones de negocio y `ManejadorGlobalExcepciones` (`{ codigo, mensaje, fecha }`).

## Configuración y variables de entorno

Configurado en [src/main/resources/application.properties](src/main/resources/application.properties):

- `server.port=8080`
- `spring.datasource.url=jdbc:postgresql://localhost:5432/llavemaestra_db`
- `DB_USER`: usuario de PostgreSQL (por defecto `postgres`).
- `DB_PASSWORD`: contraseña de PostgreSQL (por defecto `123456`).
- `JWT_SECRET`: clave HMAC de al menos 32 caracteres (por defecto `llave-maestra-clave-secreta-de-desarrollo-2026`).

## Cómo ejecutar y probar

Desde la carpeta `api/`:

```powershell
# Levantar la API en http://localhost:8080
.\mvnw.cmd spring-boot:run
```

*(En macOS/Linux: `./mvnw spring-boot:run`).*

```powershell
# Ejecutar pruebas del backend
.\mvnw.cmd test
```

## Endpoints principales

- **Autenticación (`/api/auth`):** `POST /login`, `POST /registro` (públicos).
- **Herramientas (`/api/herramientas`):** `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `PATCH /{id}/estado`.
- **Alquileres (`/api/alquileres`):** `POST`, `GET /mios`, `GET`, `PATCH /{id}/cancelar`, `PATCH /{id}/entregar`, `PATCH /{id}/devolver`.
- **Usuarios (`/api/usuarios`):** `GET`, `PATCH /{id}/estado`.
- **Reportes (`/api/reportes`):** `GET /resumen`.

Swagger UI está disponible al levantar el servidor en `http://localhost:8080/swagger-ui.html`.

## Usuarios sembrados (`DataInitializer`)

Contraseña común: `llave123`

- `admin@llavemaestra.co` (`ADMIN`, activo)
- `pedro@correo.com` (`CLIENTE`, activo)
- `diana@correo.com` (`CLIENTE`, activo)
- `jorge@correo.com` (`CLIENTE`, bloqueado)
