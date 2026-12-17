import { Component, OnInit, inject } from '@angular/core';
import { AuthService } from '../../core/auth.service';
import { UsuarioCuenta, UsuariosService } from '../../services/usuarios.service';

@Component({
  selector: 'app-clientes',
  imports: [],
  templateUrl: './clientes.html',
  styleUrl: './clientes.css',
})
export class Clientes implements OnInit {
  protected readonly servicio = inject(UsuariosService);
  protected readonly auth = inject(AuthService);

  ngOnInit(): void {
    this.servicio.cargar();
  }

  protected cambiarEstado(usuario: UsuarioCuenta): void {
    this.servicio.cambiarEstado(usuario, !usuario.activo);
  }
}
