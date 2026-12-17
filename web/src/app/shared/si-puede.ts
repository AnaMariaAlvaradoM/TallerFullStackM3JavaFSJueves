import { Directive, TemplateRef, ViewContainerRef, effect, inject, input } from '@angular/core';
import { AuthService } from '../core/auth.service';
import { Permiso } from '../core/permisos';

@Directive({
  selector: '[appSiPuede]',
})
export class SiPuede {
  private readonly auth = inject(AuthService);
  private readonly template = inject(TemplateRef<unknown>);
  private readonly viewContainer = inject(ViewContainerRef);

  readonly appSiPuede = input.required<Permiso>();
  private visible = false;

  constructor() {
    effect(() => {
      const permitido = this.auth.permisos().includes(this.appSiPuede());
      if (permitido && !this.visible) {
        this.viewContainer.createEmbeddedView(this.template);
        this.visible = true;
      } else if (!permitido && this.visible) {
        this.viewContainer.clear();
        this.visible = false;
      }
    });
  }
}
