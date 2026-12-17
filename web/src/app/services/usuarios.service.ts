import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { API_URL } from '../core/api';
import { mensajeDeError } from '../core/errores';
import { Rol } from '../core/permisos';

export interface UsuarioCuenta {
  id: number;
  nombre: string;
  email: string;
  rol: Rol;
  activo: boolean;
  creadoEn: string;
}

@Injectable({ providedIn: 'root' })
export class UsuariosService {
  private readonly http = inject(HttpClient);

  private readonly _usuarios = signal<UsuarioCuenta[]>([]);
  private readonly _cargando = signal(false);
  private readonly _error = signal<string | null>(null);

  readonly usuarios = this._usuarios.asReadonly();
  readonly cargando = this._cargando.asReadonly();
  readonly error = this._error.asReadonly();

  cargar(): void {
    this._cargando.set(true);
    this._error.set(null);

    this.http.get<UsuarioCuenta[]>(`${API_URL}/usuarios`).subscribe({
      next: (lista) => {
        this._usuarios.set(lista);
        this._cargando.set(false);
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
        this._cargando.set(false);
      },
    });
  }

  cambiarEstado(usuario: UsuarioCuenta, activo: boolean): void {
    this._error.set(null);

    this.http
      .patch<UsuarioCuenta>(`${API_URL}/usuarios/${usuario.id}/estado`, { activo })
      .subscribe({
        next: (actualizado) => {
          this._usuarios.update((lista) =>
            lista.map((item) => (item.id === actualizado.id ? actualizado : item)),
          );
        },
        error: (err) => {
          this._error.set(mensajeDeError(err));
        },
      });
  }
}
