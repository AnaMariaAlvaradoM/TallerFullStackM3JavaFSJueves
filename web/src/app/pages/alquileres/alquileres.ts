import { Component, OnInit, inject, signal } from '@angular/core';
import { pesos } from '../../core/formato';
import { Alquiler, AlquileresService } from '../../services/alquileres.service';

@Component({
  selector: 'app-alquileres',
  templateUrl: './alquileres.html',
  styleUrl: './alquileres.css',
})
export class Alquileres implements OnInit {
  protected readonly servicio = inject(AlquileresService);
  protected readonly pesos = pesos;

  protected readonly alquileres = this.servicio.alquileres;
  protected readonly cargando = this.servicio.cargando;
  protected readonly error = this.servicio.error;

  protected readonly filtroEstado = signal<string>('');

  ngOnInit(): void {
    this.cargarTodos();
  }

  protected cargarTodos(): void {
    const estado = this.filtroEstado();
    this.servicio.cargarTodos(estado || undefined);
  }

  protected onFiltroChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.filtroEstado.set(select.value);
    this.cargarTodos();
  }

  protected entregar(alquiler: Alquiler): void {
    this.servicio.entregar(alquiler);
  }

  protected devolver(alquiler: Alquiler): void {
    this.servicio.devolver(alquiler);
  }

  protected puedeEntregar(alquiler: Alquiler): boolean {
    return alquiler.estado === 'RESERVADO';
  }

  protected puedeDevolver(alquiler: Alquiler): boolean {
    return alquiler.estado === 'ENTREGADO';
  }
}
