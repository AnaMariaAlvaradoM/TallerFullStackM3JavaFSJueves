import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { validarCuenta } from '../../core/validaciones';

@Component({
  selector: 'app-registro',
  imports: [FormsModule, RouterLink],
  templateUrl: './registro.html',
  styleUrl: './registro.css',
})
export class Registro {
  protected readonly router = inject(Router);
  protected readonly authService = inject(AuthService);

  protected readonly cargando = this.authService.cargando;
  protected readonly error = this.authService.error;
  protected readonly erroresFormulario = signal<string[]>([]);

  protected onSubmit(event: Event): void {
    event.preventDefault();
    const form = event.target as HTMLFormElement;
    const formData = new FormData(form);

    const nombre = formData.get('nombre') as string;
    const email = formData.get('email') as string;
    const password = formData.get('password') as string;
    const confirmacion = formData.get('confirmacion') as string;

    const errores = validarCuenta({ nombre, email, password }, confirmacion);

    if (errores.length > 0) {
      this.erroresFormulario.set(errores);
      return;
    }

    this.erroresFormulario.set([]);
    this.authService.registrarse({ nombre, email, password });
  }
}
