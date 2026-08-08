import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MdmApiService } from '../../core/mdm-api.service';
import { ExternalReference } from '../../core/models';
import { HasPermissionDirective } from '../../core/has-permission.directive';

/** Cross-system identity mapping screen (R-09). */
@Component({
  selector: 'app-external-ref',
  standalone: true,
  imports: [
    CommonModule, FormsModule, HasPermissionDirective,
    MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatListModule,
  ],
  template: `
    <mat-card>
      <mat-card-title>External references</mat-card-title>
      <mat-card-content>
        <div style="display:flex; gap:8px; flex-wrap:wrap; align-items:baseline">
          <mat-form-field appearance="outline">
            <mat-label>Entity type</mat-label>
            <mat-select [(ngModel)]="entityType">
              <mat-option value="Customer">Customer</mat-option>
              <mat-option value="Organization">Organization</mat-option>
              <mat-option value="Person">Person</mat-option>
              <mat-option value="Address">Address</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Entity id (UUID)</mat-label>
            <input matInput [(ngModel)]="entityId" />
          </mat-form-field>
          <button mat-raised-button (click)="load()" [disabled]="!entityId">
            <mat-icon>search</mat-icon> Load
          </button>
        </div>

        <mat-list>
          <mat-list-item *ngFor="let r of refs()">
            {{ r.systemName }} / {{ r.externalId }}
            <span *ngIf="r.externalContext"> ({{ r.externalContext }})</span>
          </mat-list-item>
        </mat-list>

        <!-- PERMISSION-CHECK (STUB): create gated by *hasPermission -->
        <div *hasPermission="'externalReference.manage'" style="display:flex; gap:8px; flex-wrap:wrap; align-items:baseline">
          <mat-form-field appearance="outline">
            <mat-label>System</mat-label>
            <input matInput [(ngModel)]="systemName" placeholder="SAP_ERP" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>External id</mat-label>
            <input matInput [(ngModel)]="externalId" />
          </mat-form-field>
          <button mat-raised-button color="primary" (click)="create()"
                  [disabled]="!entityId || !systemName || !externalId">
            <mat-icon>add_link</mat-icon> Add mapping
          </button>
        </div>
      </mat-card-content>
    </mat-card>
  `,
})
export class ExternalRefComponent {
  private api = inject(MdmApiService);

  entityType = 'Customer';
  entityId = '';
  systemName = '';
  externalId = '';
  refs = signal<ExternalReference[]>([]);

  load(): void {
    this.api.externalRefs(this.entityType, this.entityId).subscribe((r) => this.refs.set(r));
  }

  create(): void {
    this.api
      .createExternalRef({
        entityType: this.entityType,
        entityId: this.entityId,
        systemName: this.systemName,
        externalId: this.externalId,
      })
      .subscribe(() => {
        this.systemName = '';
        this.externalId = '';
        this.load();
      });
  }
}

