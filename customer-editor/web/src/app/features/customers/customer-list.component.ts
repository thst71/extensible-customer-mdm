import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatCardModule } from '@angular/material/card';
import { MdmApiService } from '../../core/mdm-api.service';
import { Customer } from '../../core/models';
import { HasPermissionDirective } from '../../core/has-permission.directive';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule, HasPermissionDirective,
    MatTableModule, MatButtonModule, MatIconModule, MatFormFieldModule, MatInputModule, MatCardModule,
  ],
  template: `
    <mat-card>
      <mat-card-title>Customers</mat-card-title>
      <mat-card-content>
        <!-- PERMISSION-CHECK (STUB): create action gated by *hasPermission -->
        <div style="display:flex; gap:8px; align-items:baseline" *hasPermission="'customer.write'">
          <mat-form-field appearance="outline">
            <mat-label>New customer name</mat-label>
            <input matInput [(ngModel)]="newName" />
          </mat-form-field>
          <button mat-raised-button color="primary" (click)="create()" [disabled]="!newName">
            <mat-icon>add</mat-icon> Create
          </button>
        </div>

        <table mat-table [dataSource]="customers()" class="mat-elevation-z1" style="width:100%">
          <ng-container matColumnDef="name">
            <th mat-header-cell *matHeaderCellDef>Name</th>
            <td mat-cell *matCellDef="let c">{{ c.name }}</td>
          </ng-container>
          <ng-container matColumnDef="active">
            <th mat-header-cell *matHeaderCellDef>Active</th>
            <td mat-cell *matCellDef="let c">{{ c.active ? 'yes' : 'no' }}</td>
          </ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef></th>
            <td mat-cell *matCellDef="let c">
              <a mat-button color="primary" [routerLink]="['/customers', c.id]">Open</a>
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="cols"></tr>
          <tr mat-row *matRowDef="let row; columns: cols"></tr>
        </table>
      </mat-card-content>
    </mat-card>
  `,
})
export class CustomerListComponent implements OnInit {
  private api = inject(MdmApiService);
  cols = ['name', 'active', 'actions'];
  customers = signal<Customer[]>([]);
  newName = '';

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.api.listCustomers().subscribe((cs) => this.customers.set(cs));
  }

  create(): void {
    this.api.createCustomer(this.newName).subscribe(() => {
      this.newName = '';
      this.reload();
    });
  }
}

