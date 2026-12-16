import { Component, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HerramientasService, Herramienta, HerramientaRequest, CategoriaHerramienta } from '../../services/herramientas.service';
import { mensajeDeError } from '../../core/errores';

@Component({
  selector: 'app-herramienta-form',
  imports: [FormsModule],
  templateUrl: './herramienta-form.html',
  styleUrl: './herramienta-form.css',
})
export class HerramientaForm {
  protected readonly id = input<string>();
  protected readonly router = inject(Router);
  protected readonly herramientasService = inject(HerramientasService);

  protected readonly herramienta = signal<Herramienta | null>(null);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const idActual = this.id();
    if (idActual) {
      const idNum = parseInt(idActual, 10);
      this.cargando.set(true);

      this.herramientasService.obtener(idNum).subscribe({
        next: (herramienta) => {
          this.herramienta.set(herramienta);
          this.cargando.set(false);
        },
        error: (err) => {
          this.error.set('No se pudo cargar la herramienta');
          this.cargando.set(false);
        },
      });
    }
  }

  protected onSubmit(event: Event): void {
    event.preventDefault();
    const form = event.target as HTMLFormElement;
    const formData = new FormData(form);

    const datos: HerramientaRequest = {
      nombre: formData.get('nombre') as string,
      categoria: formData.get('categoria') as CategoriaHerramienta,
      descripcion: formData.get('descripcion') as string || null,
      precioDia: Number(formData.get('precioDia')),
      deposito: Number(formData.get('deposito')),
      unidades: Number(formData.get('unidades')),
      imagenUrl: formData.get('imagenUrl') as string || null,
    };

    this.error.set(null);

    const idActual = this.id();
    if (idActual) {
      const idNum = parseInt(idActual, 10);
      this.herramientasService.actualizar(idNum, datos).subscribe({
        next: () => {
          this.router.navigate(['/herramientas']);
        },
        error: (err) => {
          this.error.set(mensajeDeError(err));
        },
      });
    } else {
      this.herramientasService.crear(datos).subscribe({
        next: () => {
          this.router.navigate(['/herramientas']);
        },
        error: (err) => {
          this.error.set(mensajeDeError(err));
        },
      });
    }
  }
}
