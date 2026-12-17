import { Component, ElementRef, OnInit, ViewChild, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { mensajeDeError } from '../../core/errores';
import { pesos } from '../../core/formato';
import { calcularDias, validarAlquiler } from '../../core/validaciones';
import { AlquileresService, CrearAlquilerRequest } from '../../services/alquileres.service';
import { Herramienta, HerramientasService } from '../../services/herramientas.service';

function hoyLocal(): string {
  const fecha = new Date();
  const mes = String(fecha.getMonth() + 1).padStart(2, '0');
  const dia = String(fecha.getDate()).padStart(2, '0');
  return `${fecha.getFullYear()}-${mes}-${dia}`;
}

@Component({
  selector: 'app-alquilar',
  imports: [FormsModule],
  templateUrl: './alquilar.html',
  styleUrl: './alquilar.css',
})
export class Alquilar implements OnInit {
  protected readonly id = input.required<string>();
  protected readonly router = inject(Router);
  protected readonly herramientasService = inject(HerramientasService);
  protected readonly alquileresService = inject(AlquileresService);
  protected readonly pesos = pesos;

  @ViewChild('fechaInicio') fechaInicioInput!: ElementRef<HTMLInputElement>;
  @ViewChild('fechaFin') fechaFinInput!: ElementRef<HTMLInputElement>;

  protected readonly herramienta = signal<Herramienta | null>(null);
  protected readonly cargando = signal(false);
  protected readonly errorCarga = signal<string | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly erroresFormulario = signal<string[]>([]);
  protected readonly resumenValor = signal<string>('');

  ngOnInit(): void {
    const idNum = parseInt(this.id(), 10);
    this.cargando.set(true);

    this.herramientasService.obtener(idNum).subscribe({
      next: (herramienta) => {
        this.herramienta.set(herramienta);
        this.cargando.set(false);
      },
      error: (err) => {
        this.errorCarga.set(mensajeDeError(err));
        this.cargando.set(false);
      },
    });
  }

  protected actualizarResumen(): void {
    const fechaInicio = this.fechaInicioInput?.nativeElement?.value;
    const fechaFin = this.fechaFinInput?.nativeElement?.value;

    if (fechaInicio && fechaFin) {
      const dias = calcularDias(fechaInicio, fechaFin);
      const herramienta = this.herramienta();
      if (herramienta && dias > 0) {
        const valorTotal = dias * herramienta.precioDia;
        this.resumenValor.set(`${dias} días · ${this.pesos(valorTotal)}`);
      } else {
        this.resumenValor.set('');
      }
    } else {
      this.resumenValor.set('');
    }
  }

  protected onSubmit(event: Event): void {
    event.preventDefault();
    const form = event.target as HTMLFormElement;
    const formData = new FormData(form);

    const fechaInicio = (formData.get('fechaInicio') as string) ?? '';
    const fechaFin = (formData.get('fechaFin') as string) ?? '';

    const errores = validarAlquiler({ fechaInicio, fechaFin }, hoyLocal());

    if (errores.length > 0) {
      this.erroresFormulario.set(errores);
      this.error.set(null);
      return;
    }

    this.erroresFormulario.set([]);
    this.error.set(null);

    const idNum = parseInt(this.id(), 10);
    const datos: CrearAlquilerRequest = {
      herramientaId: idNum,
      fechaInicio,
      fechaFin,
    };

    this.alquileresService.crear(datos).subscribe({
      next: () => {
        void this.router.navigateByUrl('/mis-alquileres');
      },
      error: (err) => {
        this.error.set(mensajeDeError(err));
      },
    });
  }
}
