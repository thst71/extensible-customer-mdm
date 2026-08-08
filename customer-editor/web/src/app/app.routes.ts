import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'customers' },
  {
    path: 'customers',
    canActivate: [authGuard], // PERMISSION-CHECK (STUB): route guard, currently allow-all.
    loadComponent: () =>
      import('./features/customers/customer-list.component').then((m) => m.CustomerListComponent),
  },
  {
    path: 'customers/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/customers/customer-workspace.component').then((m) => m.CustomerWorkspaceComponent),
  },
  {
    path: 'external-references',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/external-refs/external-ref.component').then((m) => m.ExternalRefComponent),
  },
  { path: '**', redirectTo: 'customers' },
];

