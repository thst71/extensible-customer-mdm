# Agent Execution Context: Customer Master Data Domain

> **Purpose**: Machine-readable specification and agent instructions for interacting with, querying, and extending the Customer Master Data Management (MDM) Kernel.

---

## System Identity & Invariants

```yaml
domain: Customer Master Data Management (MDM)
bounded_context: CustomerMasterData
temporal_model: PresentStateOnly (Current Golden Record)
primary_key_type: VARBINARY (16-byte UUIDv4/UUIDv7)
audit_fields:
  created_at: TIMESTAMP NOT NULL
  created_by: VARCHAR NOT NULL (Human-readable string, NO FK constraint)
  updated_at: TIMESTAMP NOT NULL
  updated_by: VARCHAR NOT NULL (Human-readable string, NO FK constraint)
compliance_rules:
  gdpr: Person table reflects binary presence only. Do NOT store HR lifecycle/employment dates in MDM.
  security: Do NOT model RBAC/ABAC inside core MDM tables. Security operates via external IAM domain using entity anchors.
```

---

## Entity Relationship Graph

```yaml
entities:
  Customer:
    description: Invariant account and contractual tenant root.
    table: Customer
    pk: id (VARBINARY)
    attributes: [name, created_at, created_by, updated_at, updated_by]

  Organization:
    description: Structural tree representing legal entities, companies, families, or branches.
    table: Organization
    pk: id (VARBINARY)
    fks:
      customer_id: Customer.id
      organizationtype_id: OrganizationType.id
      super_organization_id: Organization.id (Self-referencing tree, top node NULL)
    attributes: [created_at, created_by, updated_at, updated_by]

  Person:
    description: Individual human profiles attached to organizations and customer accounts.
    table: Person
    pk: id (VARBINARY)
    fks:
      organization_id: Organization.id (NOT NULL)
      customer_id: Customer.id (NOT NULL)
    attributes: [name, lastname, created_at, created_by, updated_at, updated_by]

  Address:
    description: Spatial physical locations.
    table: Address
    pk: id (VARBINARY)
    fks:
      customer_id: Customer.id
      country_id: Country.id
      state_id: State.id
    attributes: [label, address_1, address_2, address_3, zip, city, created_at, created_by, updated_at, updated_by]

junction_tables:
  OrganizationAddress:
    pks: [organization_id, address_id]
    fks:
      organization_id: Organization.id
      address_id: Address.id
  PersonAddress:
    pks: [person_id, address_id]
    fks:
      person_id: Person.id
      address_id: Address.id
  AddressAddressType:
    pks: [address_type_id, address_id]
    fks:
      address_type_id: AddressType.id
      address_id: Address.id

lookup_tables:
  OrganizationType: [id, default_name] # 'single person', 'family', 'company', 'corporation'
  AddressType: [id, default_name]       # 'Billing', 'Shipping', 'HQ'
  Country: [id, iso_code, default_name] # ISO 3-letter (DEU, USA, JPN)
  State: [id, default_name]
```

---

## Use-Case Mapping Matrix for AI Agents

| Business Concept | Schema Expression | Notes for Agents |
| :--- | :--- | :--- |
| **B2C Single Person** | `Customer` + `Organization` (`OrganizationType`="single person") + `Person` | `Person.organization_id` is mandatory (`NOT NULL`). Always pair a B2C `Person` with a single-person `Organization`. |
| **Family / SMB Account** | `Customer` + 1 `Organization` + N `Person` records | All `Person` records share the same `customer_id` and `organization_id`. |
| **Corporate Branch Tree** | `Organization` hierarchy via `super_organization_id` | Top HQ has `super_organization_id = NULL`. Regional/local branches reference parent `Organization.id`. |
| **Shared Org Address** | `OrganizationAddress` junction | Billing/HQ locations linked at organization level. |
| **Individual Person Address** | `PersonAddress` junction | Recipient/home delivery locations linked per person. |

---

## Extension Anchors & Integration Patterns

When generating code, SQL migrations, or service contracts for adjacent domains, use these explicit anchor contracts:

```yaml
extension_anchors:
  IAM_Security_Domain:
    anchor_keys: [customer_id, organization_id, person_id]
    rule: Access control models (roles, permissions, scopes) must be defined in the IAM domain, referencing these keys out-of-band.
  
  Tax_Legal_Domain:
    anchor_keys: [organization_id, customer_id]
    rule: Tax profiles (VAT IDs, tax exemption certificates) attach via external tables referencing Organization.id.
  
  Payment_Domain:
    anchor_keys: [customer_id, person_id]
    rule: PCI-DSS payment vaults reference Customer.id / Person.id. Do NOT store tokens or card data in MDM.

  External_Synchronization:
    table: ExternalReference
    schema:
      id: VARBINARY (PK)
      entity_type: VARCHAR # 'Customer', 'Organization', 'Person', 'Address'
      entity_id: VARBINARY # Target MDM PK
      system_name: VARCHAR # 'SAP_ERP', 'SALESFORCE', 'STRIPE'
      external_id: VARCHAR # External key
      external_context: VARCHAR # 'AccountID', 'ContactID'
```

---

## Code & SQL Generation Rules for AI Agents

1. **Target DBMS**: PostgreSQL. `VARBINARY(16)` in the DDL represents a 16-byte UUID; for native PostgreSQL prefer the `uuid` type (or `bytea` with `CHECK (octet_length(id) = 16)`).
2. **Audit Field Requirement**: Every new table added to the MDM schema MUST include `created_at`, `created_by`, `updated_at`, `updated_by`. Timestamps default to `CURRENT_TIMESTAMP`; `updated_at` is maintained by the shared `set_updated_at()` BEFORE UPDATE trigger.
3. **No FK on `created_by` / `updated_by`**: Always use `VARCHAR NOT NULL` for actor audit fields without Foreign Key constraints to prevent breaking GDPR anonymization routines.
4. **Present-State Queries**: Do NOT write `WHERE valid_to IS NULL` filters in MDM queries. Operational MDM reflects current golden state only.
5. **Primary Key Format**: Always use `VARBINARY(16)` for primary keys. When interfacing with application code, convert 16-byte binary UUIDs to standard UUID string representation in the API mapping layer.
6. **Index all FK columns**: PostgreSQL does not auto-index FK columns; add an explicit index for each.
7. **Cross-table invariants live in the application layer**: Tenant alignment (`Person.customer_id == Organization.customer_id`, `Address.customer_id == Organization.customer_id`) and org-tree cycle-freedom are enforced in the application (with `FOR UPDATE` / advisory locks under concurrency), NOT via DB triggers. A nightly data-quality report provides a DB-side safety net. See `PERFORMANCE_CONSIDERATIONS.md`.
