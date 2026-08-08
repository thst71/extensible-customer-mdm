import { CanActivate, ExecutionContext, Injectable } from '@nestjs/common';

/**
 * BFF-level authorization enforcement point (R-10).
 *
 * PERMISSION-CHECK (STUB): this guard currently allows every request. A real implementation
 * would (1) resolve the authenticated principal from the session/cookie, (2) map the route +
 * scope (customerId/organizationId from params/query) to a required permission, and
 * (3) return false / throw ForbiddenException when the principal lacks it.
 */
@Injectable()
export class PermissionGuard implements CanActivate {
  canActivate(context: ExecutionContext): boolean {
    const req = context.switchToHttp().getRequest();
    // PERMISSION-CHECK: derive required permission from req.method + req.route + scope here.
    // Example (disabled): return this.principal(req).can(action, scope);
    void req;
    return true;
  }
}

