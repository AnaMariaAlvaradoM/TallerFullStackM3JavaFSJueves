import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { fechaCorta, pesos } from '../../core/formato';
import { hoyComoTexto } from '../../core/validaciones';
import { Alquiler, AlquileresService, sePuedeCancelar } from '../../services/alquileres.service';

@Component({
  imports: [RouterLink],
  selector: 'app-mis-alquileres',
  styleUrl: './mis-alquileres.css',
  templateUrl: './mis-alquileres.html',
})
export class MisAlquileres {
  private alquileresService = inject(AlquileresService);

  alquileres = this.alquileresService.alquileres;
  cargando = this.alquileresService.cargando;
  error = this.alquileresService.error;

  pesos = pesos;
  fechaCorta = fechaCorta;

  // Id del alquiler que espera confirmación para cancelarse
  porConfirmar = signal<number | null>(null);

  constructor() {
    this.alquileresService.cargarMios();
  }

  // La regla vive en alquileres.service.ts: aquí solo se le pregunta
  sePuedeCancelar(alquiler: Alquiler): boolean {
    return sePuedeCancelar(alquiler, hoyComoTexto());
  }

  confirmarCancelacion(alquiler: Alquiler) {
    this.alquileresService.cancelar(alquiler);
    this.porConfirmar.set(null);
  }
}