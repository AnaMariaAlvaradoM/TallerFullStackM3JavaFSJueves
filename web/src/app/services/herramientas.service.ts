import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../core/api';
import { mensajeDeError } from '../core/errores';

export type CategoriaHerramienta = 'ELECTRICA' | 'CONSTRUCCION' | 'JARDIN' | 'MEDICION';

export interface Herramienta {
  id: number;
  nombre: string;
  categoria: CategoriaHerramienta;
  descripcion: string | null;
  precioDia: number;
  deposito: number;
  unidades: number;
  imagenUrl: string | null;
  activa: boolean;
}

export interface HerramientaRequest {
  nombre: string;
  categoria: CategoriaHerramienta;
  descripcion: string | null;
  precioDia: number;
  deposito: number;
  unidades: number;
  imagenUrl: string | null;
}

@Injectable({ providedIn: 'root' })
export class HerramientasService {
  private readonly http = inject(HttpClient);

  private readonly _herramientas = signal<Herramienta[]>([]);
  private readonly _cargando = signal(false);
  private readonly _error = signal<string | null>(null);

  readonly herramientas = this._herramientas.asReadonly();
  readonly cargando = this._cargando.asReadonly();
  readonly error = this._error.asReadonly();

  cargar(): void {
    this._cargando.set(true);
    this._error.set(null);

    this.http.get<Herramienta[]>(`${API_URL}/herramientas`).subscribe({
      next: (lista) => {
        this._herramientas.set(lista);
        this._cargando.set(false);
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
        this._cargando.set(false);
      },
    });
  }

  cambiarEstado(herramienta: Herramienta, activa: boolean): void {
    this._error.set(null);

    this.http
      .patch<Herramienta>(`${API_URL}/herramientas/${herramienta.id}/estado`, { activa })
      .subscribe({
        next: (actualizada) => {
          this._herramientas.update((lista) =>
            lista.map((item) => (item.id === actualizada.id ? actualizada : item)),
          );
        },
        error: (err) => {
          this._error.set(mensajeDeError(err));
        },
      });
  }

  obtener(id: number): Observable<Herramienta> {
    return this.http.get<Herramienta>(`${API_URL}/herramientas/${id}`);
  }

  crear(datos: HerramientaRequest): Observable<Herramienta> {
    return this.http.post<Herramienta>(`${API_URL}/herramientas`, datos);
  }

  actualizar(id: number, datos: HerramientaRequest): Observable<Herramienta> {
    return this.http.put<Herramienta>(`${API_URL}/herramientas/${id}`, datos);
  }
}
