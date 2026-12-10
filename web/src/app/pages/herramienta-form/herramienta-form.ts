import { Component, OnInit, inject, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { mensajeDeError } from '../../core/errores';
import {
  Categoria,
  DatosHerramienta,
  Herramienta,
  HerramientasService,
  NOMBRE_CATEGORIA
} from '../../services/herramientas.service';

@Component({
  imports: [RouterLink],
  selector: 'app-herramienta-form',
  styleUrl: './herramienta-form.css',
  templateUrl: './herramienta-form.html',
})
export class HerramientaForm implements OnInit {
  private herramientasService = inject(HerramientasService);
  private router = inject(Router);

  // No llega en /herramientas/nueva; en /herramientas/:id/editar llega de la URL
  id = input<string>();

  herramienta = signal<Herramienta | null>(null);
  error = signal<string | null>(null);
  enviando = signal(false);

  categorias = Object.entries(NOMBRE_CATEGORIA) as [Categoria, string][];

  ngOnInit() {
    const id = this.id();
    if (!id) {
      return;
    }
    this.herramientasService.obtener(Number(id)).subscribe({
      next: (herramienta) => this.herramienta.set(herramienta),
      error: (error: HttpErrorResponse) => this.error.set(mensajeDeError(error))
    });
  }

  guardar(evento: SubmitEvent) {
    evento.preventDefault();
    const datos = new FormData(evento.target as HTMLFormElement);
    const herramienta: DatosHerramienta = {
      nombre: String(datos.get('nombre') ?? '').trim(),
      categoria: String(datos.get('categoria') ?? '') as Categoria,
      descripcion: String(datos.get('descripcion') ?? '').trim() || null,
      precioDia: Number(datos.get('precioDia')),
      deposito: Number(datos.get('deposito')),
      unidades: Number(datos.get('unidades')),
      imagenUrl: String(datos.get('imagenUrl') ?? '').trim() || null
    };

    this.error.set(null);
    this.enviando.set(true);

    const id = this.id();
    const peticion = id
      ? this.herramientasService.actualizar(Number(id), herramienta)
      : this.herramientasService.crear(herramienta);

    peticion.subscribe({
      next: () => {
        this.enviando.set(false);
        this.router.navigateByUrl('/herramientas');
      },
      error: (error: HttpErrorResponse) => {
        this.enviando.set(false);
        this.error.set(mensajeDeError(error));
      }
    });
  }
}
