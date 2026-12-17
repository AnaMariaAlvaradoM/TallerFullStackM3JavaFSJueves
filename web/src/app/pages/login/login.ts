import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

interface UsuarioDemo {
  email: string;
  rol: 'ADMIN' | 'CLIENTE';
  bloqueado?: boolean;
}

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  protected readonly auth = inject(AuthService);

  protected email = '';
  protected password = '';

  protected readonly usuariosDisponibles: UsuarioDemo[] = [
    { email: 'admin@llavemaestra.co', rol: 'ADMIN' },
    { email: 'pedro@correo.com', rol: 'CLIENTE' },
    { email: 'diana@correo.com', rol: 'CLIENTE' },
    { email: 'jorge@correo.com', rol: 'CLIENTE', bloqueado: true },
  ];

  protected enviar(): void {
    this.auth.iniciarSesion({ email: this.email.trim(), password: this.password });
  }

  protected usarCuenta(email: string): void {
    this.email = email;
    this.password = 'llave123';
  }
}
