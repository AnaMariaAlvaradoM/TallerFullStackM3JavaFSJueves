import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { pesos } from '../../core/formato';
import { Herramienta, HerramientasService } from '../../services/herramientas.service';
import { SiPuede } from '../../shared/si-puede';

@Component({
  selector: 'app-herramientas',
  imports: [RouterLink, SiPuede],
  templateUrl: './herramientas.html',
  styleUrl: './herramientas.css',
})
export class Herramientas implements OnInit {
  protected readonly servicio = inject(HerramientasService);
  protected readonly pesos = pesos;

  ngOnInit(): void {
    this.servicio.cargar();
  }

  protected cambiarEstado(herramienta: Herramienta): void {
    this.servicio.cambiarEstado(herramienta, !herramienta.activa);
  }
}
