import { Routes } from '@angular/router';
import { authGuard } from './core/auth-guard';
import { permisoGuard } from './core/permiso-guard';

export const routes: Routes = [

  {
    path: 'registro',
    title: 'Crear cuenta · Llave',
    loadComponent: () => import('./pages/registro/registro').then(m => m.Registro)
  },
  {
    path: 'login',
    title: 'Iniciar sesión · Llave',
    loadComponent: () => import('./pages/login/login').then(m => m.Login)
  },

  {
    path: 'herramientas/nueva',
    title: 'Nueva herramienta · Llave',
    canActivate: [authGuard, permisoGuard('HERRAMIENTAS_GESTIONAR')],
    loadComponent: () => import('./pages/herramienta-form/herramienta-form').then(m => m.HerramientaForm)
  },
  {
    path: 'herramientas/:id/editar',
    title: 'Editar herramienta · Llave',
    canActivate: [authGuard, permisoGuard('HERRAMIENTAS_GESTIONAR')],
    loadComponent: () => import('./pages/herramienta-form/herramienta-form').then(m => m.HerramientaForm)
  },
  {
    path: 'herramientas',
    title: 'Herramientas · Llave',
    canActivate: [authGuard, permisoGuard('HERRAMIENTAS_VER')],
    loadComponent: () => import('./pages/herramientas/herramientas').then(m => m.Herramientas)
  },
  {
    path: 'panel',
    title: 'Panel · Llave',
    canActivate: [authGuard, permisoGuard('REPORTES_VER')],
    loadComponent: () => import('./pages/panel/panel').then(m => m.Panel)
  },
  {
    path: 'herramientas/:id/alquilar',
    title: 'Alquilar · Llave',
    canActivate: [authGuard, permisoGuard('ALQUILERES_CREAR')],
    loadComponent: () => import('./pages/alquilar/alquilar').then(m => m.Alquilar)
  },
  {
    path: 'alquileres',
    title: 'Alquileres · Llave',
    canActivate: [authGuard, permisoGuard('ALQUILERES_VER_TODOS')],
    loadComponent: () => import('./pages/alquileres/alquileres').then(m => m.Alquileres)
  },
  {
    path: 'mis-alquileres',
    title: 'Mis alquileres · Llave',
    canActivate: [authGuard, permisoGuard('ALQUILERES_VER_PROPIOS')],
    loadComponent: () => import('./pages/mis-alquileres/mis-alquileres').then(m => m.MisAlquileres)
  },
  {
    path: 'clientes',
    title: 'Clientes · Llave',
    canActivate: [authGuard, permisoGuard('CLIENTES_GESTIONAR')],
    loadComponent: () => import('./pages/clientes/clientes').then(m => m.Clientes)
  },
  {
    path: 'sin-acceso',
    title: 'Sin acceso · Llave',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/sin-acceso/sin-acceso').then(m => m.SinAcceso)
  },
  { path: '', pathMatch: 'full', redirectTo: 'herramientas' },
  { path: '**', redirectTo: 'herramientas' }




];
