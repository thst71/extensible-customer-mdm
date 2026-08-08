import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, MatToolbarModule, MatButtonModule, MatIconModule],
  template: `
    <mat-toolbar color="primary">
      <mat-icon>hub</mat-icon>
      <span style="margin-left:8px">Customer MDM Editor</span>
      <span class="spacer"></span>
      <a mat-button routerLink="/customers"><mat-icon>groups</mat-icon> Customers</a>
      <a mat-button routerLink="/external-references"><mat-icon>sync_alt</mat-icon> External Refs</a>
    </mat-toolbar>
    <div class="container">
      <router-outlet></router-outlet>
    </div>
  `,
})
export class AppComponent {}

