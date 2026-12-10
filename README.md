# Llave Maestra · Sistema de alquiler de herramientas

## Qué es

Llave Maestra es una alquiladora de herramientas en Cajicá. Su dueño, Hernán Rojas, llevaba todo en un cuaderno y le pasó de todo: alquiló la misma mezcladora a dos clientes, un cliente canceló algo que no era suyo y otro vio lo que se les cobra a los demás. Este sistema resuelve eso: cada persona entra con su cuenta y ve solo lo que le corresponde; los clientes alquilan herramientas por días sin que el sistema entregue más unidades de las que existen; y Hernán gestiona entregas, devoluciones, clientes, catálogo y un panel con lo facturado y los alquileres vencidos.

## Tecnologías

- **Backend:** Java 17, Spring Boot 4, Spring Security, Spring Data JPA, Bean Validation
- **Autenticación:** JWT firmado (jjwt) y permisos con `hasAuthority`
- **Base de datos:** PostgreSQL
- **Frontend:** Angular 22 (componentes standalone, señales, `@for`/`@if`, lazy loading con `loadComponent`)
- **Documentación de la API:** Swagger / OpenAPI (springdoc)

## Cómo levantarlo

Requisitos: JDK 17 o superior, Node.js 24 LTS, Angular CLI 22, PostgreSQL y Git.

1. Clona el repositorio y entra a la carpeta.
2. En PostgreSQL (pgAdmin) crea una base de datos **vacía** llamada `llave_db`.
3. Backend (puerto 8080). Desde la raíz:

```bash
cd api
mvnw.cmd spring-boot:run      # Windows
./mvnw spring-boot:run        # macOS / Linux
```

   Espera el mensaje `Started LlaveMaestraApplication`. Swagger queda en http://localhost:8080/swagger-ui.html

4. Frontend (puerto 4200). En otra terminal, desde la raíz:

```bash
cd web
npm install
ng serve
```

5. Abre http://localhost:4200 e inicia sesión con un usuario de prueba.

Al arrancar con la base vacía, el sistema siembra usuarios, herramientas y un alquiler vencido de ejemplo. Si quieres volver a sembrar, vacía las tablas o recrea `llave_db`.

## Variables de entorno

| Variable | Para qué sirve | Valor por defecto |
|---|---|---|
| `DB_USER` | Usuario de PostgreSQL | `postgres` |
| `DB_PASSWORD` | Contraseña de PostgreSQL | `postgres` |
| `JWT_SECRET` | Clave con la que se firman los tokens (mínimo 32 caracteres) | Una clave de desarrollo |

En producción debes definir `JWT_SECRET` y `DB_PASSWORD`: quien conozca la clave del JWT puede fabricar tokens con todos los permisos. Opcional: los orígenes permitidos por CORS (por defecto `http://localhost:4200`).

## Usuarios de prueba

Clave de todas las cuentas: `llave123`

| Nombre | Email | Rol | Estado |
|---|---|---|---|
| Hernán Rojas | `admin@llavemaestra.co` | ADMIN | Activo |
| Pedro Salazar | `pedro@correo.com` | CLIENTE | Activo |
| Diana Mejía | `diana@correo.com` | CLIENTE | Activo |
| Jorge Pinzón | `jorge@correo.com` | CLIENTE | Bloqueado (no puede entrar) |

## Roles y permisos

| Permiso | ADMIN | CLIENTE |
|---|---|---|
| `HERRAMIENTAS_VER` | ✅ | ✅ |
| `HERRAMIENTAS_GESTIONAR` | ✅ | |
| `ALQUILERES_CREAR` | | ✅ |
| `ALQUILERES_VER_PROPIOS` | | ✅ |
| `ALQUILERES_CANCELAR_PROPIOS` | | ✅ |
| `ALQUILERES_VER_TODOS` | ✅ | |
| `ALQUILERES_GESTIONAR` | ✅ | |
| `CLIENTES_GESTIONAR` | ✅ | |
| `REPORTES_VER` | ✅ | |

## Decisiones técnicas

- **La seguridad vive en el backend, no en la interfaz.** Cada endpoint se protege con `@PreAuthorize("hasAuthority(...)")`. Angular solo oculta botones; si alguien escribe la URL a mano, el servidor responde `403`.
- **El token se revalida contra la base de datos en cada petición.** El filtro JWT carga a la persona y exige que esté activa. Así, cuando Hernán bloquea a un cliente, su token deja de servir de inmediato, aunque siga vigente.
- **El backend calcula lo que importa; el JSON nunca decide.** El cliente sale del token, y los días, el valor total y el depósito los calcula el servidor. Un cliente no puede alquilar a nombre de otro ni inventar un precio.
- **El registro no acepta rol.** `RegistroRequest` no tiene el campo `rol` y el servicio siempre crea un `CLIENTE`, para que nadie se vuelva administrador desde el registro.
- **Errores y credenciales sin filtraciones.** Todo error responde `{ codigo, mensaje, fecha }` sin detalles del servidor, y una clave incorrecta y un email inexistente dan el mismo `401`, para no revelar qué cuentas existen.

## Demo

Video de la demo (máximo 3 minutos): 