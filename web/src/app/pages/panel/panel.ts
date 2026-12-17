import { Component, OnInit, inject, signal } from '@angular/core';
import { mensajeDeError } from '../../core/errores';
import { pesos } from '../../core/formato';
import { ReportesService, Resumen } from '../../services/reportes.service';

@Component({
  selector: 'app-panel',
  templateUrl: './panel.html',
  styleUrl: './panel.css',
})
export class Panel implements OnInit {
  private readonly servicio = inject(ReportesService);
  protected readonly pesos = pesos;

  protected readonly resumen = signal<Resumen | null>(null);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.cargando.set(true);
    this.servicio.resumen().subscribe({
      next: (datos) => {
        this.resumen.set(datos);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeDeError(err));
        this.cargando.set(false);
      },
    });
  }
}
