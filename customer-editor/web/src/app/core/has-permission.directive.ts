import { Directive, Input, TemplateRef, ViewContainerRef, inject } from '@angular/core';
import { PermissionAction, PermissionService } from './permission.service';

/**
 * Structural directive to show/hide UI based on a permission (R-10).
 *
 * Usage: {@code <button *hasPermission="'person.merge'">Merge</button>}
 *
 * PERMISSION-CHECK (STUB): resolves via {@link PermissionService} (currently allow-all).
 */
@Directive({ selector: '[hasPermission]', standalone: true })
export class HasPermissionDirective {
  private tpl = inject(TemplateRef<unknown>);
  private vcr = inject(ViewContainerRef);
  private permissions = inject(PermissionService);

  @Input() set hasPermission(action: PermissionAction) {
    this.vcr.clear();
    // PERMISSION-CHECK: render only when allowed.
    if (this.permissions.can(action)) {
      this.vcr.createEmbeddedView(this.tpl);
    }
  }
}

