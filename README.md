# Customer Master Data Kernel (MDM)

A domain-driven, highly extensible **Customer Master Data Management (MDM) Kernel** designed for enterprise systems (SuC — *System under Consideration*).

This architecture implements a clean separation of concerns by isolating **Customer Master Data (Identity, Organization, Location)** from adjacent operational domains (Access Control/IAM, Tax, Payments, Commerce, and Analytics).

---

## 1. Domain Architecture & EA Design Patterns

### Domain-Driven Design (DDD) Bounded Context
* **Bounded Context**: **Customer Master Data Domain**.
* **Responsibility**: Maintain the **Current Golden Record** for customer accounts, legal structures, physical locations, and related human actors.
* **Present-State Paradigm**: Operational MDM reflects the present state. Temporal history, state transitions, and time-travel analytics are decoupled and offloaded to Data Warehousing via Change Data Capture (CDC) or event logging.

### Enterprise Architecture (EA) Patterns Applied

```
                                ┌────────────────────────┐
                                │   IAM Access Domain    │ (RBAC / Scopes)
                                └───────────┬────────────┘
                                            │ (Anchors)
                                            ▼
 ┌─────────────────────────────────────────────────────────────────────────────────────┐
 │                             CUSTOMER MDM KERNEL                                     │
 │  ┌──────────────┐         ┌──────────────────┐         ┌─────────────────────────┐  │
 │  │   Customer   │◄────────┤   Organization   │◄────────┤         Person          │  │
 │  └──────────────┘         └────────┬─────────┘         └────────────┬────────────┘  │
 │                                    │                                │               │
 │                                    ▼                                ▼               │
 │                           ┌──────────────────────────────────────────────────┐      │
 │                           │                     Address                      │      │
 │                           └──────────────────────────────────────────────────┘      │
 └──────────────────────────────────────────┬──────────────────────────────────────────┘
                                            │ (Anchors via VARBINARY IDs)
         ┌─────────────────┬────────────────┼─────────────────┬────────────────┐
         ▼                 ▼                ▼                 ▼                ▼
┌─────────────────┐ ┌─────────────┐  ┌─────────────┐  ┌──────────────┐ ┌──────────────┐
│  Tax & Legal    │ │  Payments   │  │  Commerce   │  │ External Sync│ │ Analytics    │
│  Registration   │ │  (PCI Vault)│  │  (Orders)   │  │ (Ref Mapping)│ │ (CDC / DWH)  │
└─────────────────┘ └─────────────┘  └─────────────┘  └──────────────┘ └──────────────┘
```

1. **Master Data Kernel Pattern**: The kernel contains no business transactional logic, payment card data, or authorization policies. It provides stable entity anchors (`VARBINARY` UUIDs) for adjacent domains.
2. **Polymorphic External Mapping Pattern**: Multi-system enterprise integration (SAP ERP, Salesforce, Stripe) is decoupled via a central `ExternalReference` contract.
3. **Decoupled Security / Scoped IAM**: Authorization does not rely on organizational hierarchy traversal. IAM scopes anchor to `customer_id` or `organization_id` in a separate, unlinked security domain.
4. **GDPR Data Minimization**: `Person` master data reflects binary presence only. Sensitive HR lifecycle dates (employment contracts, background checks) remain isolated in HR/IAM domains.

---

## 2. Core Schema Structure

### Target DBMS
The DDL is generated for **PostgreSQL** (erd-editor database flag `16`).

### Primary Key Standard
All entities utilize fixed-length 16-byte binary UUID primary keys (`id`), for UUIDv4 or time-ordered UUIDv7. The modeller emits `VARBINARY(16)`; for a native PostgreSQL deployment this maps to the `uuid` type (recommended — exactly 16 bytes, sortable, indexable) or `bytea` (with `CHECK (octet_length(id) = 16)`).

### Indexing Standard
Every foreign-key column carries an explicit index. PostgreSQL does **not** auto-index FK columns (only the referenced PK), so joins and FK checks would otherwise degrade to sequential scans.

### Cross-Table Invariants
Cross-table consistency rules (tenant alignment such as `Person.customer_id == Organization.customer_id`, and org-tree cycle-freedom) are enforced in the **application layer**, not via DB triggers, to avoid write-path read-amplification and lock contention. See [`PERFORMANCE_CONSIDERATIONS.md`](PERFORMANCE_CONSIDERATIONS.md) for the trade-off analysis.

### Audit Trail Metadata Standard
All entities include four standardized audit tracking fields:
* `created_at` (`TIMESTAMP`): Creation timestamp in UTC.
* `created_by` (`VARCHAR`): Human-readable actor identifier (e.g., `john.doe@company.com`, `SYSTEM_IMPORT`). **No FK constraint** to guarantee GDPR resiliency and audit immutability.
* `updated_at` (`TIMESTAMP`): Last modification timestamp in UTC.
* `updated_by` (`VARCHAR`): Human-readable actor identifier. **No FK constraint**.

---

## 3. Supported Business Use Cases & Schema Alignment

### Use Case `r-001`: Single B2C Customer
* **Requirement**: Represent an individual consumer interacting directly with SuC.
* **Schema Representation**:
  - `Customer`: Acts as the invariant account root.
  - `Organization`: Created with an `OrganizationType` of *"a single person"*.
  - `Person`: Holds personal name details (`name`, `lastname`) linked to the single-person `Organization` and `Customer`.
  - `Address`: Linked via `PersonAddress` $\rightarrow$ `Address`.

### Use Case `R-002`: Multi-Person Accounts (Families, Small SMB Buyers)
* **Requirement**: Represent customers with multiple associated individuals (e.g., family plans, multi-buyer SMBs).
* **Schema Representation**:
  - `Customer`: The overall account / contract root (*"The Miller Family"* or *"Acme Supplies LLC"*).
  - `Organization`: Represents the family or SMB (`organizationtype_id` = *"family"* or *"company"*).
  - `Person`: Multiple `Person` records reference the same `organization_id` and `customer_id` in a **1-to-Many** relationship.
  - `Address`: Shared household/office addresses link via `OrganizationAddress`; individual recipient addresses link via `PersonAddress`.

### Use Case `R-003`: Globally Distributed Corporate Enterprises
* **Requirement**: Represent multinational corporate customers with complex, multi-tiered global branch networks.
* **Schema Representation**:
  - `Customer`: Global corporate account root (*"Acme Global Corp"*).
  - `Organization` Tree: Uses the self-referencing foreign key **`super_organization_id`** to construct an arbitrary N-tier corporate hierarchy:
    - *Top Node (`super_organization_id = NULL`)*: Global HQ.
    - *Tier 2 Nodes*: Regional HQs (EMEA, APAC, Americas).
    - *Tier 3 Nodes*: Local branches (*Acme Germany GmbH*, *Tokyo Branch*).
  - `Address`, `Country`, `State`: Global site locations link via `OrganizationAddress` to normalized ISO-3166 3-letter country codes (`Country.iso_code`, e.g., `DEU`, `USA`).

### Auditability & Governance
* **In-Row Actor Snapshots**: Provides immediate operational visibility into who performed changes without join penalties.
* **Unconstrained Actor Strings**: Prevents audit log corruption or cascade failures when user accounts are purged under GDPR compliance.

---

## 4. Extension Points & Adjacent Domain Contracts

The MDM Kernel provides explicit **Domain Extension Anchors** for integration:

### 1. Identity & Access Management (IAM / Security Domain)
* **Extension Point**: `Customer.id`, `Organization.id`, `Person.id`.
* **Pattern**: Security roles and permissions are defined in an IAM domain. A `PersonRoleAssignment` table maps a `Person.id` to a `Role` with an explicit `Scope` (e.g., `Scope = Customer` for global IT admins, `Scope = Organization` for branch managers).

### 2. Tax & Legal Identity Domain
* **Extension Point**: `Organization.id`.
* **Pattern**: Attach tax profile tables (e.g., `OrganizationTaxProfile` holding VAT IDs, tax exemption certificates, and corporate registration numbers) referencing `Organization.id`.

### 3. Payment & PCI-DSS Compliance Domain
* **Extension Point**: `Customer.id` or `Person.id`.
* **Pattern**: Payment tokens, credit card mandates, and PSP references are stored in a dedicated, PCI-compliant vault referencing `Customer.id`. High-security payment controls operate independently of MDM read permissions.

### 4. Commerce & Webshop Domain
* **Extension Point**: `OrganizationAddress.id`, `Person.id`.
* **Pattern**: Channel-specific rules (e.g., webshop checkout delivery eligibility dates, staging draft statuses) live in the Commerce domain referencing `OrganizationAddress.id`. Operational checkout logic filters addresses based on status (`ACTIVE` vs `DRAFT`).

### 5. Data Warehouse & Change Data Capture (CDC)
* **Extension Point**: Database WAL / Binlog stream.
* **Pattern**: The database streams all mutations to Kafka/Debezium. The Data Warehouse builds Slowly Changing Dimensions (SCD Type 2) and historic timelines downstream without polluting the operational MDM.

### 6. External System Reference Mapping
* **Extension Point**: `ExternalReference` Table (defined in the core DDL).
* **Pattern**: Unified cross-system identity mapping. `entity_id` is a polymorphic anchor (no FK, by design). A `UNIQUE (system_name, entity_type, external_id)` index guarantees race-safe dedup of mappings:
  ```sql
  CREATE TABLE ExternalReference (
    id               VARBINARY(16) PRIMARY KEY,
    entity_type      VARCHAR NOT NULL, -- 'Customer', 'Organization', 'Person', 'Address'
    entity_id        VARBINARY(16) NOT NULL, -- Core MDM UUID
    system_name      VARCHAR NOT NULL, -- 'SAP_ERP', 'SALESFORCE', 'STRIPE'
    external_id      VARCHAR NOT NULL, -- External system identifier
    external_context VARCHAR           -- 'AccountID', 'ContactID', etc.
  );
  ```

---

## 5. Artifact Reference
* **SQL DDL Schema**: [`extensible-customer-database.sql`](./extensible-customer-database.sql)
* **ERD Specification**: [`extensible-customer-database.json`](./extensible-customer-database.json)
* **Performance Considerations (App vs. DB checks)**: [`PERFORMANCE_CONSIDERATIONS.md`](PERFORMANCE_CONSIDERATIONS.md)
