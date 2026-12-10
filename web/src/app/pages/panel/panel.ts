import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { mensajeDeError } from '../../core/errores';
import { fechaCorta, pesos } from '../../core/formato';
import { ReportesService, Resumen } from '../../services/reportes.service';

@Component({
  imports: [],
  selector: 'app-panel',
  styleUrl: './panel.css',
  templateUrl: './panel.html',
})
export class Panel implements OnInit {
  private reportesService = inject(ReportesService);

  resumen = signal<Resumen | null>(null);
  error = signal<string | null>(null);

  pesos = pesos;
  fechaCorta = fechaCorta;

  // El panel no suma nada: muestra lo que calcula el backend
  ngOnInit() {
    this.reportesService.resumen().subscribe({
      next: (resumen) => this.resumen.set(resumen),
      error: (error: HttpErrorResponse) => this.error.set(mensajeDeError(error))
    });
  }
}
