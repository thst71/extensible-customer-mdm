import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { PermissionService } from './permission.service';

/**
 * Route-level authorization (R-10).
 * PERMISSION-CHECK (STUB): delegates to {@link PermissionService}, which currently allows all.
 */
export const authGuard: CanActivateFn = () => {
  const permissions = inject(PermissionService);
  // PERMISSION-CHECK: map the target route to a required action here.
  return permissions.can('customer.read');
};

