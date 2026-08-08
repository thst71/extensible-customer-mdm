import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { MatTreeModule, MatTreeNestedDataSource } from '@angular/material/tree';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { NestedTreeControl } from '@angular/cdk/tree';
import { MdmApiService } from '../../core/mdm-api.service';
import { Country, NamedRef, Organization, OrgTreeNode, Workspace } from '../../core/models';

/**
 * Customer workspace: view and MANAGE the elements of a customer.
 * - loads customer, org tree (R-02), persons and addresses (R-01, R-04) via the BFF
 * - lets stewards add organizations (R-02), persons and addresses (R-01),
 *   and link a person to an address (R-04)
 */
@Component({
  selector: 'app-customer-workspace',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatTreeModule,
    MatIconModule,
    MatListModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatExpansionModule,
    MatSnackBarModule,
  ],
  template: `
    <ng-container *ngIf="workspace() as ws">
      <mat-card>
        <mat-card-title>{{ ws.customer.name }}</mat-card-title>
        <mat-card-subtitle>
          last change: {{ ws.customer.audit.updatedAt }} by {{ ws.customer.audit.updatedBy }}
        </mat-card-subtitle>
      </mat-card>

      <!-- Organizations -->
      <mat-card style="margin-top:12px">
        <mat-card-title>Organization tree</mat-card-title>
        <mat-card-content>
          <mat-tree [dataSource]="treeData" [treeControl]="treeControl">
            <mat-tree-node *matTreeNodeDef="let node" matTreeNodeToggle>
              <mat-icon>corporate_fare</mat-icon>&nbsp;{{ orgLabel(node) }}
            </mat-tree-node>
            <mat-nested-tree-node *matTreeNodeDef="let node; when: hasChild">
              <div style="display:flex; align-items:center">
                <button mat-icon-button matTreeNodeToggle>
                  <mat-icon>
                    {{ treeControl.isExpanded(node) ? 'expand_more' : 'chevron_right' }}
                  </mat-icon>
                </button>
                <mat-icon>account_tree</mat-icon>&nbsp;{{ orgLabel(node) }}
              </div>
              <div [style.display]="treeControl.isExpanded(node) ? 'block' : 'none'" style="padding-left:32px">
                <ng-container matTreeNodeOutlet></ng-container>
              </div>
            </mat-nested-tree-node>
          </mat-tree>
          <p *ngIf="!ws.orgTree.length" class="muted">No organizations yet.</p>

          <mat-expansion-panel style="margin-top:8px">
            <mat-expansion-panel-header>
              <mat-panel-title><mat-icon>add</mat-icon>&nbsp;Add organization</mat-panel-title>
            </mat-expansion-panel-header>
            <form [formGroup]="orgForm" (ngSubmit)="addOrganization()" class="form-row">
              <mat-form-field appearance="outline">
                <mat-label>Organization type</mat-label>
                <mat-select formControlName="organizationTypeId">
                  <mat-option *ngFor="let t of organizationTypes()" [value]="t.id">
                    {{ t.defaultName }}
                  </mat-option>
                </mat-select>
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Parent organization (optional)</mat-label>
                <mat-select formControlName="superOrganizationId">
                  <mat-option [value]="null">— root —</mat-option>
                  <mat-option *ngFor="let o of organizations()" [value]="o.id">
                    {{ orgFlatLabel(o) }}
                  </mat-option>
                </mat-select>
              </mat-form-field>
              <button mat-raised-button color="primary" type="submit" [disabled]="orgForm.invalid || busy()">
                Add
              </button>
            </form>
          </mat-expansion-panel>
        </mat-card-content>
      </mat-card>

      <!-- Persons -->
      <mat-card style="margin-top:12px">
        <mat-card-title>Persons ({{ ws.persons.length }})</mat-card-title>
        <mat-list>
          <mat-list-item *ngFor="let p of ws.persons">{{ p.name }} {{ p.lastname }}</mat-list-item>
        </mat-list>
        <p *ngIf="!ws.persons.length" class="muted">No persons yet.</p>

        <mat-expansion-panel style="margin-top:8px">
          <mat-expansion-panel-header>
            <mat-panel-title><mat-icon>add</mat-icon>&nbsp;Add person</mat-panel-title>
          </mat-expansion-panel-header>
          <form [formGroup]="personForm" (ngSubmit)="addPerson()" class="form-row">
            <mat-form-field appearance="outline">
              <mat-label>First name</mat-label>
              <input matInput formControlName="name" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Last name</mat-label>
              <input matInput formControlName="lastname" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Organization</mat-label>
              <mat-select formControlName="organizationId">
                <mat-option *ngFor="let o of organizations()" [value]="o.id">
                  {{ orgFlatLabel(o) }}
                </mat-option>
              </mat-select>
            </mat-form-field>
            <button mat-raised-button color="primary" type="submit" [disabled]="personForm.invalid || busy()">
              Add
            </button>
          </form>
          <p *ngIf="!organizations().length" class="muted">
            Create an organization first — a person must belong to one.
          </p>
        </mat-expansion-panel>
      </mat-card>

      <!-- Addresses -->
      <mat-card style="margin-top:12px">
        <mat-card-title>Addresses ({{ ws.addresses.length }})</mat-card-title>
        <mat-list>
          <mat-list-item *ngFor="let a of ws.addresses">
            {{ a.label }} — {{ a.address1 }}, {{ a.zip }} {{ a.city }}
          </mat-list-item>
        </mat-list>
        <p *ngIf="!ws.addresses.length" class="muted">No addresses yet.</p>

        <mat-expansion-panel style="margin-top:8px">
          <mat-expansion-panel-header>
            <mat-panel-title><mat-icon>add</mat-icon>&nbsp;Add address</mat-panel-title>
          </mat-expansion-panel-header>
          <form [formGroup]="addressForm" (ngSubmit)="addAddress()" class="form-row">
            <mat-form-field appearance="outline">
              <mat-label>Label</mat-label>
              <input matInput formControlName="label" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Address line 1</mat-label>
              <input matInput formControlName="address1" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>ZIP</mat-label>
              <input matInput formControlName="zip" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>City</mat-label>
              <input matInput formControlName="city" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Country</mat-label>
              <mat-select formControlName="countryId">
                <mat-option *ngFor="let c of countries()" [value]="c.id">
                  {{ c.defaultName }} ({{ c.isoCode }})
                </mat-option>
              </mat-select>
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>State</mat-label>
              <mat-select formControlName="stateId">
                <mat-option *ngFor="let s of states()" [value]="s.id">{{ s.defaultName }}</mat-option>
              </mat-select>
            </mat-form-field>
            <button mat-raised-button color="primary" type="submit" [disabled]="addressForm.invalid || busy()">
              Add
            </button>
          </form>
        </mat-expansion-panel>
      </mat-card>

      <!-- Person <-> Address assignment (R-04) -->
      <mat-card style="margin-top:12px">
        <mat-card-title>Link person to address</mat-card-title>
        <mat-card-content>
          <form [formGroup]="assignForm" (ngSubmit)="linkPersonAddress()" class="form-row">
            <mat-form-field appearance="outline">
              <mat-label>Person</mat-label>
              <mat-select formControlName="personId">
                <mat-option *ngFor="let p of ws.persons" [value]="p.id">
                  {{ p.name }} {{ p.lastname }}
                </mat-option>
              </mat-select>
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Address</mat-label>
              <mat-select formControlName="addressId">
                <mat-option *ngFor="let a of ws.addresses" [value]="a.id">
                  {{ a.label }} — {{ a.address1 }}
                </mat-option>
              </mat-select>
            </mat-form-field>
            <button mat-raised-button color="primary" type="submit" [disabled]="assignForm.invalid || busy()">
              Link
            </button>
          </form>
          <p *ngIf="!ws.persons.length || !ws.addresses.length" class="muted">
            Add at least one person and one address to create a link.
          </p>
        </mat-card-content>
      </mat-card>

      <!-- Organization <-> Address assignment (R-04) -->
      <mat-card style="margin-top:12px">
        <mat-card-title>Link organization to address</mat-card-title>
        <mat-card-content>
          <form [formGroup]="orgAddressForm" (ngSubmit)="linkOrganizationAddress()" class="form-row">
            <mat-form-field appearance="outline">
              <mat-label>Organization</mat-label>
              <mat-select formControlName="organizationId">
                <mat-option *ngFor="let o of organizations()" [value]="o.id">
                  {{ orgFlatLabel(o) }}
                </mat-option>
              </mat-select>
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Address</mat-label>
              <mat-select formControlName="addressId">
                <mat-option *ngFor="let a of ws.addresses" [value]="a.id">
                  {{ a.label }} — {{ a.address1 }}
                </mat-option>
              </mat-select>
            </mat-form-field>
            <button mat-raised-button color="primary" type="submit" [disabled]="orgAddressForm.invalid || busy()">
              Link
            </button>
          </form>
          <p *ngIf="!organizations().length || !ws.addresses.length" class="muted">
            Add at least one organization and one address to create a link.
          </p>
        </mat-card-content>
      </mat-card>

      <!-- Address <-> AddressType assignment (R-04) -->
      <mat-card style="margin-top:12px">
        <mat-card-title>Assign address type</mat-card-title>
        <mat-card-content>
          <form [formGroup]="addressTypeForm" (ngSubmit)="assignAddressType()" class="form-row">
            <mat-form-field appearance="outline">
              <mat-label>Address</mat-label>
              <mat-select formControlName="addressId">
                <mat-option *ngFor="let a of ws.addresses" [value]="a.id">
                  {{ a.label }} — {{ a.address1 }}
                </mat-option>
              </mat-select>
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Address type</mat-label>
              <mat-select formControlName="addressTypeId">
                <mat-option *ngFor="let t of addressTypes()" [value]="t.id">
                  {{ t.defaultName }}
                </mat-option>
              </mat-select>
            </mat-form-field>
            <button mat-raised-button color="primary" type="submit" [disabled]="addressTypeForm.invalid || busy()">
              Assign
            </button>
          </form>
          <p *ngIf="!ws.addresses.length || !addressTypes().length" class="muted">
            Add an address (and ensure address types exist) to assign a type.
          </p>
        </mat-card-content>
      </mat-card>
    </ng-container>
  `,
  styles: [
    `
      .form-row {
        display: flex;
        flex-wrap: wrap;
        gap: 12px;
        align-items: center;
      }
      .form-row mat-form-field {
        min-width: 180px;
      }
      .muted {
        color: rgba(0, 0, 0, 0.6);
        font-style: italic;
      }
    `,
  ],
})
export class CustomerWorkspaceComponent implements OnInit {
  private api = inject(MdmApiService);
  private route = inject(ActivatedRoute);
  private fb = inject(FormBuilder);
  private snack = inject(MatSnackBar);

  private customerId!: string;

  workspace = signal<Workspace | null>(null);
  organizations = signal<Organization[]>([]);
  organizationTypes = signal<NamedRef[]>([]);
  countries = signal<Country[]>([]);
  states = signal<NamedRef[]>([]);
  addressTypes = signal<NamedRef[]>([]);
  busy = signal(false);

  private orgTypeName = computed(() => {
    const map = new Map<string, string>();
    for (const t of this.organizationTypes()) map.set(t.id, t.defaultName);
    return map;
  });

  treeControl = new NestedTreeControl<OrgTreeNode>((node) => node.children);
  treeData = new MatTreeNestedDataSource<OrgTreeNode>();
  hasChild = (_: number, node: OrgTreeNode) => !!node.children && node.children.length > 0;

  orgForm = this.fb.group({
    organizationTypeId: ['', Validators.required],
    superOrganizationId: this.fb.control<string | null>(null),
  });

  personForm = this.fb.group({
    name: ['', Validators.required],
    lastname: ['', Validators.required],
    organizationId: ['', Validators.required],
  });

  addressForm = this.fb.group({
    label: [''],
    address1: ['', Validators.required],
    zip: ['', Validators.required],
    city: ['', Validators.required],
    countryId: ['', Validators.required],
    stateId: ['', Validators.required],
  });

  assignForm = this.fb.group({
    personId: ['', Validators.required],
    addressId: ['', Validators.required],
  });

  orgAddressForm = this.fb.group({
    organizationId: ['', Validators.required],
    addressId: ['', Validators.required],
  });

  addressTypeForm = this.fb.group({
    addressId: ['', Validators.required],
    addressTypeId: ['', Validators.required],
  });

  ngOnInit(): void {
    this.customerId = this.route.snapshot.paramMap.get('id')!;
    // Reference data is customer-independent; load once.
    forkJoin({
      types: this.api.listOrganizationTypes(),
      countries: this.api.listCountries(),
      states: this.api.listStates(),
      addressTypes: this.api.listAddressTypes(),
    }).subscribe({
      next: (r) => {
        this.organizationTypes.set(r.types);
        this.countries.set(r.countries);
        this.states.set(r.states);
        this.addressTypes.set(r.addressTypes);
      },
      error: (e) => this.fail('Failed to load reference data', e),
    });
    this.reload();
  }

  /** Reloads the aggregated workspace and the flat organization list (for selects). */
  private reload(): void {
    forkJoin({
      ws: this.api.workspace(this.customerId),
      orgs: this.api.listOrganizations(this.customerId),
    }).subscribe({
      next: (r) => {
        this.workspace.set(r.ws);
        this.treeData.data = r.ws.orgTree;
        this.organizations.set(r.orgs);
      },
      error: (e) => this.fail('Failed to load workspace', e),
    });
  }

  orgLabel(node: OrgTreeNode): string {
    const type = this.orgTypeName().get(node.organizationTypeId) ?? 'Organization';
    return `${type} · ${node.id.slice(0, 8)}`;
  }

  orgFlatLabel(o: Organization): string {
    const type = this.orgTypeName().get(o.organizationTypeId) ?? 'Organization';
    return `${type} · ${o.id.slice(0, 8)}`;
  }

  addOrganization(): void {
    if (this.orgForm.invalid) return;
    const v = this.orgForm.getRawValue();
    this.busy.set(true);
    this.api
      .createOrganization({
        customerId: this.customerId,
        organizationTypeId: v.organizationTypeId!,
        superOrganizationId: v.superOrganizationId ?? null,
      })
      .subscribe({
        next: () => {
          this.ok('Organization added');
          this.orgForm.reset({ organizationTypeId: '', superOrganizationId: null });
          this.reload();
        },
        error: (e) => this.fail('Could not add organization', e),
      });
  }

  addPerson(): void {
    if (this.personForm.invalid) return;
    const v = this.personForm.getRawValue();
    this.busy.set(true);
    this.api
      .createPerson({
        name: v.name!,
        lastname: v.lastname!,
        organizationId: v.organizationId!,
        customerId: this.customerId,
      })
      .subscribe({
        next: () => {
          this.ok('Person added');
          this.personForm.reset({ name: '', lastname: '', organizationId: '' });
          this.reload();
        },
        error: (e) => this.fail('Could not add person', e),
      });
  }

  addAddress(): void {
    if (this.addressForm.invalid) return;
    const v = this.addressForm.getRawValue();
    this.busy.set(true);
    this.api
      .createAddress({
        customerId: this.customerId,
        label: v.label ?? '',
        address1: v.address1!,
        zip: v.zip!,
        city: v.city!,
        countryId: v.countryId!,
        stateId: v.stateId!,
      })
      .subscribe({
        next: () => {
          this.ok('Address added');
          this.addressForm.reset({
            label: '',
            address1: '',
            zip: '',
            city: '',
            countryId: '',
            stateId: '',
          });
          this.reload();
        },
        error: (e) => this.fail('Could not add address', e),
      });
  }

  linkPersonAddress(): void {
    if (this.assignForm.invalid) return;
    const v = this.assignForm.getRawValue();
    this.busy.set(true);
    this.api.attachPersonAddress(v.personId!, v.addressId!).subscribe({
      next: () => {
        this.ok('Person linked to address');
        this.assignForm.reset({ personId: '', addressId: '' });
        this.busy.set(false);
      },
      error: (e) => this.fail('Could not link person to address', e),
    });
  }

  linkOrganizationAddress(): void {
    if (this.orgAddressForm.invalid) return;
    const v = this.orgAddressForm.getRawValue();
    this.busy.set(true);
    this.api.attachOrganizationAddress(v.organizationId!, v.addressId!).subscribe({
      next: () => {
        this.ok('Organization linked to address');
        this.orgAddressForm.reset({ organizationId: '', addressId: '' });
        this.busy.set(false);
      },
      error: (e) => this.fail('Could not link organization to address', e),
    });
  }

  assignAddressType(): void {
    if (this.addressTypeForm.invalid) return;
    const v = this.addressTypeForm.getRawValue();
    this.busy.set(true);
    this.api.addAddressType(v.addressId!, v.addressTypeId!).subscribe({
      next: () => {
        this.ok('Address type assigned');
        this.addressTypeForm.reset({ addressId: '', addressTypeId: '' });
        this.busy.set(false);
      },
      error: (e) => this.fail('Could not assign address type', e),
    });
  }

  private ok(message: string): void {
    this.busy.set(false);
    this.snack.open(message, 'OK', { duration: 2500 });
  }

  private fail(message: string, err: unknown): void {
    this.busy.set(false);
    // Surface the API problem+json detail when available.
    const detail =
      (err as { error?: { detail?: string; message?: string } })?.error?.detail ??
      (err as { error?: { message?: string } })?.error?.message ??
      (err as { message?: string })?.message ??
      '';
    this.snack.open(detail ? `${message}: ${detail}` : message, 'Dismiss', { duration: 5000 });
  }
}

