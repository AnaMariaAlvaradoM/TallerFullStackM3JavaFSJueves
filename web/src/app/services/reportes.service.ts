import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../core/api';
import { Alquiler } from './alquileres.service';

export interface MasAlquilada {
    herramienta: string;
    alquileres: number;
}

export interface Resumen {
    ingresosMes: number;
    alquileresActivos: number;
    vencidos: Alquiler[];
    masAlquiladas: MasAlquilada[];
}

@Injectable({ providedIn: 'root' })
export class ReportesService {
    private http = inject(HttpClient);

    // GET /api/reportes/resumen (exige REPORTES_VER): el backend calcula, Angular solo muestra
    resumen(): Observable<Resumen> {
        return this.http.get<Resumen>(`${API_URL}/reportes/resumen`);
    }
}