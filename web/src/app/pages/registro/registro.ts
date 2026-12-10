import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { validarCuenta } from '../../core/validaciones';

@Component({
  imports: [RouterLink],
  selector: 'app-registro',
  styleUrl: './registro.css',
  templateUrl: './registro.html',
})
export class Registro {
  private authService = inject(AuthService);

  // El error del backend (por ejemplo 409 por email repetido) viene del servicio
  error = this.authService.error;
  cargando = this.authService.cargando;
  errores = signal<string[]>([]);

  registrar(evento: SubmitEvent) {
    evento.preventDefault();
    const datos = new FormData(evento.target as HTMLFormElement);
    const cuenta = {
      nombre: String(datos.get('nombre') ?? '').trim(),
      email: String(datos.get('email') ?? '').trim(),
      password: String(datos.get('password') ?? '')
    };
    const confirmacion = String(datos.get('confirmacion') ?? '');

    this.errores.set(validarCuenta(cuenta, confirmacion));
    if (this.errores().length > 0) {
      return;
    }

    // Solo { nombre, email, password }: ni la confirmación ni un rol
    this.authService.registrarse(cuenta);
  }
}
