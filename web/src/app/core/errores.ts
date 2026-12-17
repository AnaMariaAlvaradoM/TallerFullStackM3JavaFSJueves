import { HttpErrorResponse } from '@angular/common/http';

export function mensajeDeError(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'No se pudo conectar con el servidor';
  }
  if (error.status === 403) {
    return 'No tienes el permiso necesario para realizar esta acción';
  }
  const cuerpo = error.error as { mensaje?: unknown } | string | null;
  if (cuerpo && typeof cuerpo === 'object' && typeof cuerpo.mensaje === 'string' && cuerpo.mensaje.trim()) {
    return cuerpo.mensaje;
  }
  if (typeof cuerpo === 'string' && cuerpo.trim()) {
    return cuerpo;
  }
  return 'Ocurrió un error inesperado';
}
