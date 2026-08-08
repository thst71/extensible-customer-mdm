export interface Audit {
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
}

export interface Customer {
  id: string;
  name: string;
  active: boolean;
  version: number;
  audit: Audit;
}

export interface OrgTreeNode {
  id: string;
  organizationTypeId: string;
  children: OrgTreeNode[];
}

/** Flat organization (as returned by GET /api/organizations?customerId=). */
export interface Organization {
  id: string;
  customerId: string;
  organizationTypeId: string;
  superOrganizationId?: string | null;
  active: boolean;
  version: number;
  audit: Audit;
}

/** Country reference/master data (R-03). */
export interface Country {
  id: string;
  isoCode: string;
  defaultName: string;
  version: number;
  audit: Audit;
}

/** Name-only reference data: State, AddressType, OrganizationType (R-03). */
export interface NamedRef {
  id: string;
  defaultName: string;
  version: number;
  audit: Audit;
}

export interface Person {
  id: string;
  name: string;
  lastname: string;
  organizationId: string;
  customerId: string;
  active: boolean;
  version: number;
  audit: Audit;
}

export interface Address {
  id: string;
  customerId: string;
  label: string;
  address1: string;
  address2?: string;
  address3?: string;
  zip: string;
  city: string;
  countryId: string;
  stateId: string;
  active: boolean;
  version: number;
  audit: Audit;
}

export interface ExternalReference {
  id: string;
  entityType: string;
  entityId: string;
  systemName: string;
  externalId: string;
  externalContext?: string;
  version: number;
  audit: Audit;
}

export interface Workspace {
  customer: Customer;
  orgTree: OrgTreeNode[];
  persons: Person[];
  addresses: Address[];
}

