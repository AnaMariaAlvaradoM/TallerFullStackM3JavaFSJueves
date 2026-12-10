import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { DESCRIPCION_PERMISO, NOMBRE_ROL, Permiso } from './core/permisos';


interface EnlaceMenu {
  ruta: string;
  texto: string;
  permiso: Permiso;
  testid: string;
}

const MENU: EnlaceMenu[] = [
  { ruta: '/herramientas', texto: 'Herramientas', permiso: 'HERRAMIENTAS_VER', testid: 'menu-herramientas' },
  { ruta: '/clientes', texto: 'Clientes', permiso: 'CLIENTES_GESTIONAR', testid: 'menu-clientes' },
  { ruta: '/mis-alquileres', texto: 'Mis alquileres', permiso: 'ALQUILERES_VER_PROPIOS', testid: 'menu-mis-alquileres' },
  { ruta: '/panel', texto: 'Panel', permiso: 'REPORTES_VER', testid: 'menu-panel' },
  { ruta: '/alquileres', texto: 'Alquileres', permiso: 'ALQUILERES_VER_TODOS', testid: 'menu-alquileres' },

];

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {

  authService = inject(AuthService);

  descripcionPermiso = DESCRIPCION_PERMISO;

  enlaces = computed(() => MENU.filter(enlace => this.authService.puede(enlace.permiso)));

  nombreRol = computed(() => {
    const rol = this.authService.rol();
    return rol ? NOMBRE_ROL[rol] : '';
  });
}
