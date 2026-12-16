import { Component, OnInit, inject, signal } from '@angular/core';
import { pesos } from '../../core/formato';
import { Alquiler, AlquileresService } from '../../services/alquileres.service';

function hoyLocal(): string {
  const fecha = new Date();
  const mes = String(fecha.getMonth() + 1).padStart(2, '0');
  const dia = String(fecha.getDate()).padStart(2, '0');
  return `${fecha.getFullYear()}-${mes}-${dia}`;
}

@Component({
  selector: 'app-mis-alquileres',
  templateUrl: './mis-alquileres.html',
  styleUrl: './mis-alquileres.css',
})
export class MisAlquileres implements OnInit {
  protected readonly servicio = inject(AlquileresService);
  protected readonly pesos = pesos;

  protected readonly alquileres = this.servicio.alquileres;
  protected readonly cargando = this.servicio.cargando;
  protected readonly error = this.servicio.error;

  protected readonly alquilerACancelar = signal<number | null>(null);

  ngOnInit(): void {
    this.servicio.cargarMios();
  }

  protected puedeCancelar(alquiler: Alquiler): boolean {
    if (alquiler.estado !== 'RESERVADO') {
      return false;
    }
    return alquiler.fechaInicio > hoyLocal();
  }

  protected iniciarCancelacion(id: number): void {
    this.alquilerACancelar.set(id);
  }

  protected confirmarCancelacion(): void {
    const id = this.alquilerACancelar();
    if (id === null) {
      return;
    }

    const alquiler = this.alquileres().find((a) => a.id === id);
    if (alquiler) {
      this.servicio.cancelar(alquiler);
    }

    this.alquilerACancelar.set(null);
  }

  protected cancelarConfirmacion(): void {
    this.alquilerACancelar.set(null);
  }
}
