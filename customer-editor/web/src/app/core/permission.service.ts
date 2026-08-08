import { Injectable } from '@angular/core';

/**
 * Central client-side permission check (R-10).
 *
 * PERMISSION-CHECK (STUB): every check returns true. A real implementation would evaluate the
 * authenticated principal's roles/scopes (loaded from the BFF) against the requested action.
 * UI code should call {@link can} rather than hiding features ad-hoc, so switching this on
 * later is a single-file change.
 */
export type PermissionAction =
  | 'customer.read' | 'customer.write'
  | 'organization.write'
  | 'referenceData.manage'
  | 'externalReference.manage'
  | 'person.merge';

@Injectable({ providedIn: 'root' })
export class PermissionService {
  can(_action: PermissionAction, _scope?: { customerId?: string; organizationId?: string }): boolean {
    // PERMISSION-CHECK: always allow in this iteration.
    return true;
  }
}

