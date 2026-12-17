import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { API_URL } from './api';
import { mensajeDeError } from './errores';
import { Permiso, Rol } from './permisos';

const CLAVE_TOKEN = 'llave_token';

interface PayloadJwt {
  sub?: string;
  nombre?: string;
  rol?: Rol;
  permisos?: Permiso[];
  exp?: number;
}

function decodificarPayload(token: string): PayloadJwt | null {
  try {
    const partes = token.split('.');
    if (partes.length !== 3) return null;
    const base64 = partes[1].replace(/-/g, '+').replace(/_/g, '/');
    const relleno = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
    const binario = atob(relleno);
    const bytes = Uint8Array.from(binario, (c) => c.charCodeAt(0));
    const json = new TextDecoder().decode(bytes);
    return JSON.parse(json) as PayloadJwt;
  } catch {
    return null;
  }
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly _token = signal<string | null>(localStorage.getItem(CLAVE_TOKEN));
  private readonly _error = signal<string | null>(null);
  private readonly _cargando = signal(false);

  readonly token = this._token.asReadonly();
  readonly error = this._error.asReadonly();
  readonly cargando = this._cargando.asReadonly();

  private readonly payload = computed(() => {
    const t = this._token();
    return t ? decodificarPayload(t) : null;
  });

  readonly sesionActiva = computed(() => {
    const p = this.payload();
    return !!p && typeof p.exp === 'number' && p.exp * 1000 > Date.now();
  });

  readonly nombre = computed(() => (this.sesionActiva() ? (this.payload()?.nombre ?? '') : ''));
  readonly email = computed(() => (this.sesionActiva() ? (this.payload()?.sub ?? '') : ''));
  readonly rol = computed<Rol | null>(() => (this.sesionActiva() ? (this.payload()?.rol ?? null) : null));
  readonly permisos = computed<Permiso[]>(() => (this.sesionActiva() ? (this.payload()?.permisos ?? []) : []));

  puede(permiso: Permiso): boolean {
    return this.permisos().includes(permiso);
  }

  iniciarSesion(credenciales: { email: string; password: string }): void {
    this._cargando.set(true);
    this._error.set(null);

    this.http.post<{ token: string }>(`${API_URL}/auth/login`, credenciales).subscribe({
      next: ({ token }) => {
        localStorage.setItem(CLAVE_TOKEN, token);
        this._token.set(token);
        this._cargando.set(false);
        void this.router.navigateByUrl('/herramientas');
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
        this._cargando.set(false);
      },
    });
  }

  registrarse(datos: { nombre: string; email: string; password: string }): void {
    this._cargando.set(true);
    this._error.set(null);

    this.http.post<{ token: string }>(`${API_URL}/auth/registro`, datos).subscribe({
      next: ({ token }) => {
        localStorage.setItem(CLAVE_TOKEN, token);
        this._token.set(token);
        this._cargando.set(false);
        void this.router.navigateByUrl('/herramientas');
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
        this._cargando.set(false);
      },
    });
  }

  cerrarSesion(): void {
    localStorage.removeItem(CLAVE_TOKEN);
    this._token.set(null);
    this._error.set(null);
    void this.router.navigateByUrl('/login');
  }
}
