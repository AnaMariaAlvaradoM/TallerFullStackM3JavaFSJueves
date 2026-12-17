# Llave Maestra · Frontend Web (`web/`)

Aplicación web en Angular 22 para clientes y administración de **Llave Maestra**.

## Tecnologías

- Angular `^22.2.0` (`@angular/core`, `@angular/router`, `@angular/forms`, `@angular/common`)
- Angular CLI `^22.2.3` y `@angular/build`
- TypeScript `~6.0.2` y RxJS `~7.8.0`
- Vitest `^5.0.0` y `jsdom` para pruebas unitarias

## Estructura principal (`src/app/`)

- `core/`: `api.ts` (`API_URL = 'http://localhost:8080/api'`), `auth.service.ts` (sesión en `localStorage` bajo `llave_token`), `jwt-interceptor.ts`, `auth-guard.ts`, `permiso-guard.ts`, `permisos.ts`, `validaciones.ts`, `errores.ts`, `formato.ts`.
- `shared/`: directiva estructural `SiPuede` (`*appSiPuede`) en `si-puede.ts`.
- `services/`: `HerramientasService`, `AlquileresService`, `UsuariosService`, `ReportesService`.
- `pages/`: páginas standalone con carga diferida (`loadComponent`): `login`, `registro`, `herramientas`, `herramienta-form`, `alquilar`, `mis-alquileres`, `alquileres`, `panel`, `clientes`, `sin-acceso`.

## Cómo ejecutar y compilar

Ejecuta los comandos **dentro de la carpeta `web/`**:

```powershell
cd web

# Instalar dependencias (solo la primera vez)
npm install

# Levantar servidor de desarrollo en http://localhost:4200
ng serve -o
```

*(También puedes usar `npm start`).*

```powershell
# Compilar para producción (genera dist/llave-maestra-web)
npm run build

# Ejecutar pruebas unitarias de Angular
npm test
```

## Rutas de la aplicación

- Públicas: `/login`, `/registro`.
- Protegidas por sesión y permiso (`authGuard` + `permisoGuard`): `/herramientas`, `/herramientas/nueva`, `/herramientas/:id/editar`, `/herramientas/:id/alquilar`, `/mis-alquileres`, `/alquileres`, `/panel`, `/clientes`, `/sin-acceso`.

## Usuarios disponibles

- Email: `admin@llavemaestra.co` (Rol: `ADMIN`)
- Email: `pedro@correo.com` (Rol: `CLIENTE`)
- Email: `diana@correo.com` (Rol: `CLIENTE`)
- Email: `jorge@correo.com` (Rol: `CLIENTE`, bloqueado por defecto)

**Contraseña para todos:** `llave123`

Estos usuarios se crean automáticamente en `api/src/main/java/com/devsenior/llavemaestra/config/DataInitializer.java` cuando el backend arranca por primera vez. Si necesitas agregar tu propio usuario, puedes hacerlo desde la pantalla de registro (`/registro` → `POST /api/auth/registro`) o modificando `DataInitializer` en el backend.
