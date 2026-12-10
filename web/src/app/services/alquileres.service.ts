import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../core/api';
import { mensajeDeError } from '../core/errores';

export type EstadoAlquiler = 'RESERVADO' | 'ENTREGADO' | 'DEVUELTO' | 'CANCELADO';

export interface Alquiler {
  id: number;
  herramientaId: number;
  herramientaNombre: string;
  clienteId: number;
  clienteNombre: string;
  fechaInicio: string;
  fechaFin: string;
  dias: number;
  valorTotal: number;
  deposito: number;
  estado: EstadoAlquiler;
  creadoEn: string;
}

// Lo único que envía el cliente: quién alquila, los días, el valor y el estado los decide el backend
export interface NuevoAlquiler {
  herramientaId: number;
  fechaInicio: string;
  fechaFin: string;
}

// Solo se cancela lo RESERVADO que empieza después de hoy ('AAAA-MM-DD').
// Lo usa Mis alquileres; el backend lo vuelve a verificar (409).
export function sePuedeCancelar(alquiler: Alquiler, hoy: string): boolean {
  return alquiler.estado === 'RESERVADO' && alquiler.fechaInicio > hoy;
}

@Injectable({
  providedIn: 'root'
})
export class AlquileresService {
  private http = inject(HttpClient);
  private apiUrl = `${API_URL}/alquileres`;

  private lista = signal<Alquiler[]>([]);
  private cargandoSignal = signal(false);
  private errorSignal = signal<string | null>(null);

  alquileres = this.lista.asReadonly();
  cargando = this.cargandoSignal.asReadonly();
  error = this.errorSignal.asReadonly();

  // POST /api/alquileres: devuelve el Observable para que la página decida qué hacer
  crear(datos: NuevoAlquiler): Observable<Alquiler> {
    return this.http.post<Alquiler>(this.apiUrl, datos);
  }

  // GET /api/alquileres/mios: el backend sabe quién es por el token
  cargarMios() {
    this.cargandoSignal.set(true);
    this.errorSignal.set(null);

    this.http.get<Alquiler[]>(`${this.apiUrl}/mios`).subscribe({
      next: (datos) => {
        this.lista.set(datos);
        this.cargandoSignal.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.errorSignal.set(mensajeDeError(error));
        this.cargandoSignal.set(false);
      }
    });
  }

  // PATCH /api/alquileres/{id}/cancelar
  cancelar(alquiler: Alquiler) {
    this.errorSignal.set(null);

    this.http.patch<Alquiler>(`${this.apiUrl}/${alquiler.id}/cancelar`, {}).subscribe({
      next: (actualizado) => {
        this.lista.update(actuales =>
          actuales.map(a => (a.id === actualizado.id ? actualizado : a))
        );
      },
      error: (error: HttpErrorResponse) => this.errorSignal.set(mensajeDeError(error))
    });
  }

  // GET /api/alquileres[?estado=...] (exige ALQUILERES_VER_TODOS)
  cargarTodos(estado?: EstadoAlquiler) {
    this.cargandoSignal.set(true);
    this.errorSignal.set(null);
    const params = estado ? new HttpParams().set('estado', estado) : undefined;

    this.http.get<Alquiler[]>(this.apiUrl, { params }).subscribe({
      next: (datos) => {
        this.lista.set(datos);
        this.cargandoSignal.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.errorSignal.set(mensajeDeError(error));
        this.cargandoSignal.set(false);
      }
    });
  }

  entregar(alquiler: Alquiler) {
    this.cambiar(alquiler, 'entregar');
  }

  devolver(alquiler: Alquiler) {
    this.cambiar(alquiler, 'devolver');
  }

  private cambiar(alquiler: Alquiler, accion: 'entregar' | 'devolver') {
    this.errorSignal.set(null);
    this.http.patch<Alquiler>(`${this.apiUrl}/${alquiler.id}/${accion}`, {}).subscribe({
      next: (actualizado) => {
        this.lista.update(actuales =>
          actuales.map(a => (a.id === actualizado.id ? actualizado : a))
        );
      },
      error: (error: HttpErrorResponse) => this.errorSignal.set(mensajeDeError(error))
    });
  }
}