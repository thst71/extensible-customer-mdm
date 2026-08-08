import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Address,
  Country,
  Customer,
  ExternalReference,
  NamedRef,
  Organization,
  Person,
  Workspace,
} from './models';

/**
 * Talks to the BFF only (never directly to the domain API). The BFF is where the
 * authorization boundary lives (stubbed in this iteration).
 */
@Injectable({ providedIn: 'root' })
export class MdmApiService {
  private http = inject(HttpClient);

  // Customers (R-01)
  listCustomers(): Observable<Customer[]> {
    return this.http.get<Customer[]>('/api/customers');
  }
  createCustomer(name: string): Observable<Customer> {
    return this.http.post<Customer>('/api/customers', { name });
  }

  // Aggregated workspace via BFF (R-01, R-02, R-04)
  workspace(customerId: string): Observable<Workspace> {
    return this.http.get<Workspace>(`/bff/workspace/${customerId}`);
  }

  // Reference / master data (R-03)
  listCountries(): Observable<Country[]> {
    return this.http.get<Country[]>('/api/reference/countries');
  }
  listStates(): Observable<NamedRef[]> {
    return this.http.get<NamedRef[]>('/api/reference/states');
  }
  listOrganizationTypes(): Observable<NamedRef[]> {
    return this.http.get<NamedRef[]>('/api/reference/organization-types');
  }
  listAddressTypes(): Observable<NamedRef[]> {
    return this.http.get<NamedRef[]>('/api/reference/address-types');
  }

  // Organizations (R-02)
  listOrganizations(customerId: string): Observable<Organization[]> {
    return this.http.get<Organization[]>(`/api/organizations?customerId=${customerId}`);
  }
  createOrganization(body: {
    customerId: string;
    organizationTypeId: string;
    superOrganizationId?: string | null;
  }): Observable<Organization> {
    return this.http.post<Organization>('/api/organizations', body);
  }

  // Persons (R-01)
  createPerson(body: Partial<Person>): Observable<Person> {
    return this.http.post<Person>('/api/persons', body);
  }

  // Addresses (R-01)
  createAddress(body: Partial<Address>): Observable<Address> {
    return this.http.post<Address>('/api/addresses', body);
  }

  // Organization re-parent (R-02)
  reparent(orgId: string, newSuperOrganizationId: string | null, version: number): Observable<unknown> {
    return this.http.post(`/api/organizations/${orgId}/reparent`, { newSuperOrganizationId, version });
  }

  // Assignments (R-04)
  attachPersonAddress(personId: string, addressId: string): Observable<unknown> {
    return this.http.put(`/api/assignments/persons/${personId}/addresses/${addressId}`, {});
  }
  attachOrganizationAddress(organizationId: string, addressId: string): Observable<unknown> {
    return this.http.put(`/api/assignments/organizations/${organizationId}/addresses/${addressId}`, {});
  }
  addAddressType(addressId: string, addressTypeId: string): Observable<unknown> {
    return this.http.put(`/api/assignments/addresses/${addressId}/types/${addressTypeId}`, {});
  }

  // Merge (R-07)
  mergePersons(survivorId: string, duplicateId: string): Observable<Person> {
    return this.http.post<Person>('/api/merge/persons', { survivorId, duplicateId });
  }

  // External references (R-09)
  externalRefs(entityType: string, entityId: string): Observable<ExternalReference[]> {
    return this.http.get<ExternalReference[]>(
      `/api/external-references?entityType=${entityType}&entityId=${entityId}`,
    );
  }
  createExternalRef(body: Partial<ExternalReference>): Observable<ExternalReference> {
    return this.http.post<ExternalReference>('/api/external-references', body);
  }
}

