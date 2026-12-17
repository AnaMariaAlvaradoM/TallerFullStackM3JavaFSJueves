# Llave Maestra · Sistema de Alquiler de Herramientas

Sistema web full stack para la gestión de alquileres de herramientas de **Llave Maestra** en Cajicá.

## Qué es

**Llave Maestra** resuelve los problemas operativos de una alquiladora tradicional que llevaba sus registros en cuaderno: evita alquilar más unidades de las disponibles en fechas cruzadas, impide que un cliente cancele o vea alquileres de terceros, controla las herramientas activas o retiradas por reparación y permite bloquear cuentas morosas con efecto inmediato sobre sus tokens JWT.

## Tecnologías

- **Backend:** Java 21, Spring Boot 4, Spring Security, Spring Data JPA, Springdoc OpenAPI (Swagger) y JJWT.
- **Base de datos:** PostgreSQL (y H2 en memoria para pruebas automáticas).
- **Frontend:** Angular 22 (componentes standalone, señales, guards funcionales e interceptor HTTP).
- **Autenticación:** JWT (JSON Web Token) con autorización granular basada en permisos (`hasAuthority`).

## Cómo levantarlo

1. **Base de datos:** En PostgreSQL (pgAdmin), crea una base de datos vacía llamada `llave_db` (o ajusta la URL en `api/src/main/resources/application.properties` si usas `llavemaestra_db`).
2. **Backend:** Abre una terminal en `api/` (con JDK 17+ / 21 en `JAVA_HOME`) y ejecuta:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(En Windows: `.\mvnw.cmd spring-boot:run`).*
   La API queda disponible en `http://localhost:8080` y Swagger en `http://localhost:8080/swagger-ui.html`.
3. **Frontend:** Abre otra terminal en `web/`, instala las dependencias la primera vez y levanta el servidor de desarrollo:
   ```bash
   cd web
   npm install
   ng serve -o
   ```
   La aplicación web abre en `http://localhost:4200`.

## Variables de entorno

Las propiedades sensibles leen variables de entorno con un valor por defecto para desarrollo local:

- `JWT_SECRET`: clave HMAC de al menos 32 caracteres usada para firmar y validar los tokens JWT (por defecto `llave-maestra-clave-secreta-de-desarrollo-2026`).
- `DB_USER`: usuario de conexión a PostgreSQL (por defecto `postgres`).
- `DB_PASSWORD`: contraseña de conexión a PostgreSQL (por defecto `123456`).

## Usuarios de prueba

La contraseña para todas las cuentas sembradas inicialmente es `llave123`:

| Nombre | Email | Rol | Estado |
|---|---|---|---|
| Hernán Rojas | `admin@llavemaestra.co` | `ADMIN` | Activo |
| Pedro Salazar | `pedro@correo.com` | `CLIENTE` | Activo |
| Diana Mejía | `diana@correo.com` | `CLIENTE` | Activo |
| Jorge Pinzón | `jorge@correo.com` | `CLIENTE` | Bloqueado |

## Roles y permisos

El control de acceso trabaja por permisos (`Permiso`) agrupados en dos roles (`Rol`):

- `ADMIN`: `HERRAMIENTAS_VER`, `HERRAMIENTAS_GESTIONAR`, `ALQUILERES_VER_TODOS`, `ALQUILERES_GESTIONAR`, `CLIENTES_GESTIONAR`, `REPORTES_VER`.
- `CLIENTE`: `HERRAMIENTAS_VER`, `ALQUILERES_CREAR`, `ALQUILERES_VER_PROPIOS`, `ALQUILERES_CANCELAR_PROPIOS`.

## Decisiones técnicas

- **Autorización por permisos (`hasAuthority`) en lugar de roles:** desacopla cada endpoint y elemento de interfaz de un rol fijo, permitiendo validar acciones específicas tanto en Spring Security como con `*appSiPuede` en Angular.
- **Validación de cuenta activa en `JwtFilter`:** en cada petición autenticada se consulta el estado del usuario en base de datos (`isEnabled()`), de modo que bloquear a un cliente invalida de inmediato los tokens emitidos anteriormente.
- **Separación de capas e inversión de dependencias (SOLID):** los controladores dependen de interfaces en `service/` (`AlquilerService`, `AuthService`, `HerramientaService`, `ReporteService`, `UsuarioService`) implementadas en `service/impl/`, manteniendo toda la lógica de negocio y cálculos de tarifas fuera del controlador.
- **Carga diferida (`loadComponent`) en Angular:** todas las páginas se cargan bajo demanda mediante rutas standalone y las imágenes del catálogo usan `loading="lazy"` para reducir el peso inicial del navegador.

