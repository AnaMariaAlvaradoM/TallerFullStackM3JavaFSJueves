import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { mensajeDeError } from '../../core/errores';
import { pesos } from '../../core/formato';
import { calcularDias, hoyComoTexto, validarAlquiler } from '../../core/validaciones';
import { Herramienta, HerramientasService } from '../../services/herramientas.service';
import { AlquileresService } from '../../services/alquileres.service';

@Component({
  imports: [RouterLink],
  selector: 'app-alquilar',
  styleUrl: './alquilar.css',
  templateUrl: './alquilar.html',
})
export class Alquilar implements OnInit {
  private herramientasService = inject(HerramientasService);
  private alquileresService = inject(AlquileresService);
  private router = inject(Router);

  // Llega de la URL /herramientas/:id/alquilar (withComponentInputBinding)
  id = input.required<string>();

  herramienta = signal<Herramienta | null>(null);
  errorCarga = signal<string | null>(null);

  fechaInicio = signal('');
  fechaFin = signal('');
  errores = signal<string[]>([]);
  errorServidor = signal<string | null>(null);
  enviando = signal(false);

  hoy = hoyComoTexto();
  pesos = pesos;

  // Resumen ANTES de enviar. El valor definitivo lo calcula el backend.
  dias = computed(() => calcularDias(this.fechaInicio(), this.fechaFin()));
  valor = computed(() => this.dias() * (this.herramienta()?.precioDia ?? 0));

  ngOnInit() {
    this.herramientasService.obtener(Number(this.id())).subscribe({
      next: (herramienta) => this.herramienta.set(herramienta),
      error: (error: HttpErrorResponse) => this.errorCarga.set(mensajeDeError(error))
    });
  }

  // Cada cambio del formulario actualiza el resumen
  actualizar(evento: Event) {
    const datos = new FormData(evento.currentTarget as HTMLFormElement);
    this.fechaInicio.set(String(datos.get('fechaInicio') ?? ''));
    this.fechaFin.set(String(datos.get('fechaFin') ?? ''));
  }

  enviar(evento: SubmitEvent) {
    evento.preventDefault();
    const datos = new FormData(evento.target as HTMLFormElement);
    const alquiler = {
      herramientaId: Number(this.id()),
      fechaInicio: String(datos.get('fechaInicio') ?? ''),
      fechaFin: String(datos.get('fechaFin') ?? '')
    };

    this.errorServidor.set(null);
    this.errores.set(validarAlquiler(alquiler, this.hoy));
    if (this.errores().length > 0) {
      return;
    }

    this.enviando.set(true);
    this.alquileresService.crear(alquiler).subscribe({
      next: () => {
        this.enviando.set(false);
        this.router.navigateByUrl('/mis-alquileres');
      },
      error: (error: HttpErrorResponse) => {
        this.enviando.set(false);
        this.errorServidor.set(mensajeDeError(error));
      }
    });
  }
}
