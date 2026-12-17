import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../core/api';

export interface Vencido {
  id: number;
  herramientaNombre: string;
  clienteNombre: string;
  estado: string;
  fechaInicio: string;
  fechaFin: string;
  dias: number;
  valorTotal: number;
  deposito: number;
  creadoEn: string;
}

export interface MasAlquilada {
  herramienta: string;
  alquileres: number;
}

export interface Resumen {
  ingresosMes: number;
  alquileresActivos: number;
  vencidos: Vencido[];
  masAlquiladas: MasAlquilada[];
}

@Injectable({ providedIn: 'root' })
export class ReportesService {
  private readonly http = inject(HttpClient);

  resumen(): Observable<Resumen> {
    return this.http.get<Resumen>(`${API_URL}/reportes/resumen`);
  }
}
