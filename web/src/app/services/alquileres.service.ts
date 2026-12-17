import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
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

export interface CrearAlquilerRequest {
  herramientaId: number;
  fechaInicio: string;
  fechaFin: string;
}

@Injectable({ providedIn: 'root' })
export class AlquileresService {
  private readonly http = inject(HttpClient);

  private readonly _alquileres = signal<Alquiler[]>([]);
  private readonly _cargando = signal(false);
  private readonly _error = signal<string | null>(null);

  readonly alquileres = this._alquileres.asReadonly();
  readonly cargando = this._cargando.asReadonly();
  readonly error = this._error.asReadonly();

  crear(datos: CrearAlquilerRequest): Observable<Alquiler> {
    this._error.set(null);
    return this.http.post<Alquiler>(`${API_URL}/alquileres`, datos);
  }

  cargarMios(): void {
    this._cargando.set(true);
    this._error.set(null);

    this.http.get<Alquiler[]>(`${API_URL}/alquileres/mios`).subscribe({
      next: (lista) => {
        this._alquileres.set(lista);
        this._cargando.set(false);
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
        this._cargando.set(false);
      },
    });
  }

  cargarTodos(estado?: string): void {
    this._cargando.set(true);
    this._error.set(null);

    const url = estado ? `${API_URL}/alquileres?estado=${estado}` : `${API_URL}/alquileres`;
    this.http.get<Alquiler[]>(url).subscribe({
      next: (lista) => {
        this._alquileres.set(lista);
        this._cargando.set(false);
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
        this._cargando.set(false);
      },
    });
  }

  cancelar(alquiler: Alquiler): void {
    this._error.set(null);

    this.http.patch<Alquiler>(`${API_URL}/alquileres/${alquiler.id}/cancelar`, {}).subscribe({
      next: (cancelado) => {
        this._alquileres.update((lista) =>
          lista.map((item) => (item.id === cancelado.id ? cancelado : item)),
        );
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
      },
    });
  }

  entregar(alquiler: Alquiler): void {
    this._error.set(null);

    this.http.patch<Alquiler>(`${API_URL}/alquileres/${alquiler.id}/entregar`, {}).subscribe({
      next: (entregado) => {
        this._alquileres.update((lista) =>
          lista.map((item) => (item.id === entregado.id ? entregado : item)),
        );
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
      },
    });
  }

  devolver(alquiler: Alquiler): void {
    this._error.set(null);

    this.http.patch<Alquiler>(`${API_URL}/alquileres/${alquiler.id}/devolver`, {}).subscribe({
      next: (devuelto) => {
        this._alquileres.update((lista) =>
          lista.map((item) => (item.id === devuelto.id ? devuelto : item)),
        );
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
      },
    });
  }
}
