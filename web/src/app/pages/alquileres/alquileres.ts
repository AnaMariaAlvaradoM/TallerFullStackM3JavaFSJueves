import { Component, inject, signal } from '@angular/core';
import { fechaCorta, pesos } from '../../core/formato';
import { Alquiler, AlquileresService, EstadoAlquiler } from '../../services/alquileres.service';

type Filtro = EstadoAlquiler | '';

@Component({
  imports: [],
  selector: 'app-alquileres',
  styleUrl: './alquileres.css',
  templateUrl: './alquileres.html',
})
export class Alquileres {
  private alquileresService = inject(AlquileresService);

  alquileres = this.alquileresService.alquileres;
  cargando = this.alquileresService.cargando;
  error = this.alquileresService.error;

  pesos = pesos;
  fechaCorta = fechaCorta;

  filtros: { valor: Filtro; texto: string }[] = [
    { valor: '', texto: 'Todos' },
    { valor: 'RESERVADO', texto: 'Reservado' },
    { valor: 'ENTREGADO', texto: 'Entregado' },
    { valor: 'DEVUELTO', texto: 'Devuelto' },
    { valor: 'CANCELADO', texto: 'Cancelado' }
  ];

  constructor() {
    this.alquileresService.cargarTodos();
  }

  // El backend filtra: cada cambio vuelve a pedir la lista
  cambiarFiltro(evento: Event) {
    const valor = (evento.target as HTMLSelectElement).value as Filtro;
    this.alquileresService.cargarTodos(valor || undefined);
  }

  entregar(alquiler: Alquiler) {
    this.alquileresService.entregar(alquiler);
  }

  devolver(alquiler: Alquiler) {
    this.alquileresService.devolver(alquiler);
  }
}
