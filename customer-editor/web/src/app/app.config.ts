import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations';
import { routes } from './app.routes';
import { actorInterceptor } from './core/actor.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideAnimations(),
    // The actor header is added here (audit only). Real auth would attach a session token.
    provideHttpClient(withInterceptors([actorInterceptor])),
  ],
};

