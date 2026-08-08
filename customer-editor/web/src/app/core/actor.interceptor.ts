import { HttpInterceptorFn } from '@angular/common/http';

/**
 * Adds the acting steward header for audit stamping (R-08). NOT an auth mechanism — in a real
 * system the BFF derives the actor from the authenticated session.
 */
export const actorInterceptor: HttpInterceptorFn = (req, next) => {
  const actor = localStorage.getItem('mdm.actor') ?? 'steward@local';
  return next(req.clone({ setHeaders: { 'X-Actor': actor } }));
};

