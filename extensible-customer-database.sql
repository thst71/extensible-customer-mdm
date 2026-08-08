-- =============================================================================
-- Customer Master Data Kernel (MDM) — DDL
-- -----------------------------------------------------------------------------
-- Target DBMS : PostgreSQL
--
-- ID TYPE:
--   Primary keys use the native PostgreSQL `uuid` type (16 bytes, sortable,
--   indexable) holding UUIDv4 or time-ordered UUIDv7 values.
--
-- INTEGRITY NOTE (Cross-Table invariants):
--   The following invariants are intentionally NOT enforced by DB triggers to
--   avoid read-amplification and lock contention on the write path. They are
--   enforced in the APPLICATION layer (with FOR UPDATE / advisory locks where
--   concurrency matters) and monitored by a nightly data-quality report:
--     * Person.customer_id   == Organization.customer_id
--     * Address.customer_id  == Organization.customer_id (via junction usage)
--     * Organization tree: no cycles via super_organization_id
--     * Organization tree: child.customer_id == parent.customer_id
--   See PERFORMANCE_CONSIDERATIONS.md for the rationale.
--
-- MASTER DATA NOTE (Country/State):
--   Country and State are static/master-data tables and stay NOT NULL on
--   referencing rows. For countries without a sub-national "state" concept,
--   insert a sentinel row (e.g. iso_code 'ZZZ' / default_name 'N/A') and
--   reference it, rather than making the columns nullable.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- NOTE: Tables are created in ALPHABETICAL order. All foreign keys are added
-- afterwards via ALTER TABLE (see FOREIGN KEYS section), so table creation order
-- is dependency-independent.
-- -----------------------------------------------------------------------------

CREATE TABLE Address
(
  id          uuid      NOT NULL,
  customer_id uuid      NOT NULL,
  label       VARCHAR   DEFAULT 'unnamed',
  address_1   VARCHAR   NOT NULL,
  address_2   VARCHAR,
  address_3   VARCHAR,
  zip         VARCHAR   NOT NULL,
  city        VARCHAR   NOT NULL,
  country_id  uuid      NOT NULL,
  state_id    uuid      NOT NULL,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by  VARCHAR   NOT NULL,
  updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by  VARCHAR   NOT NULL,
  PRIMARY KEY (id)
);

COMMENT ON COLUMN Address.customer_id IS 'owner';
COMMENT ON COLUMN Address.label IS 'human-readable identifier';
COMMENT ON COLUMN Address.created_by IS 'human-readable actor identifier (no FK constraint)';
COMMENT ON COLUMN Address.updated_by IS 'human-readable actor identifier (no FK constraint)';

CREATE TABLE AddressAddressType
(
  address_type_id uuid      NOT NULL,
  address_id      uuid      NOT NULL,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by      VARCHAR   NOT NULL,
  updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by      VARCHAR   NOT NULL,
  PRIMARY KEY (address_type_id, address_id)
);

CREATE TABLE AddressType
(
  id           uuid      NOT NULL,
  default_name VARCHAR   NOT NULL,
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by   VARCHAR   NOT NULL,
  updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by   VARCHAR   NOT NULL,
  PRIMARY KEY (id)
);

COMMENT ON COLUMN AddressType.default_name IS 'non-localized name';

CREATE TABLE Country
(
  id           uuid      NOT NULL,
  iso_code     CHAR(3)   NOT NULL,
  default_name VARCHAR   NOT NULL,
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by   VARCHAR   NOT NULL,
  updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by   VARCHAR   NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT CK_Country_iso_code CHECK (iso_code ~ '^[A-Z]{3}$')
);

COMMENT ON TABLE Country IS 'static data table';
COMMENT ON COLUMN Country.iso_code IS 'ISO 3-letter code; use ''ZZZ'' as sentinel for unknown/N/A';
COMMENT ON COLUMN Country.default_name IS 'non-localized name of the country';

CREATE TABLE Customer
(
  id         uuid      NOT NULL,
  name       VARCHAR   NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by VARCHAR   NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by VARCHAR   NOT NULL,
  PRIMARY KEY (id)
);

COMMENT ON TABLE Customer IS 'My dearest partners';

-- -----------------------------------------------------------------------------
-- External System Reference Mapping (central cross-system identity contract for
-- SAP/Salesforce/Stripe/etc.). entity_id is a polymorphic anchor (no FK, by
-- design) to core MDM UUIDs.
-- -----------------------------------------------------------------------------
CREATE TABLE ExternalReference
(
  id               uuid      NOT NULL,
  entity_type      VARCHAR   NOT NULL, -- 'Customer', 'Organization', 'Person', 'Address'
  entity_id        uuid      NOT NULL, -- Core MDM UUID (polymorphic, no FK by design)
  system_name      VARCHAR   NOT NULL, -- 'SAP_ERP', 'SALESFORCE', 'STRIPE'
  external_id      VARCHAR   NOT NULL, -- External system identifier
  external_context VARCHAR,            -- 'AccountID', 'ContactID', etc.
  created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by       VARCHAR   NOT NULL,
  updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by       VARCHAR   NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT CK_ExternalReference_entity_type
    CHECK (entity_type IN ('Customer', 'Organization', 'Person', 'Address'))
);

COMMENT ON TABLE ExternalReference IS 'polymorphic cross-system identity mapping';
COMMENT ON COLUMN ExternalReference.entity_id IS 'polymorphic MDM anchor; no FK constraint by design';

-- Race-safe dedup of external mappings (the only reliable place to enforce it).
CREATE UNIQUE INDEX UQ_ExternalReference_mapping
  ON ExternalReference (system_name, entity_type, external_id);
-- Reverse lookup: "give me all external ids for this MDM entity".
CREATE INDEX IX_ExternalReference_entity
  ON ExternalReference (entity_type, entity_id);

CREATE TABLE Organization
(
  id                    uuid      NOT NULL,
  customer_id           uuid      NOT NULL,
  organizationtype_id   uuid      NOT NULL,
  super_organization_id uuid,
  created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by            VARCHAR   NOT NULL,
  updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by            VARCHAR   NOT NULL,
  PRIMARY KEY (id)
);

COMMENT ON TABLE Organization IS 'org structure tree';
COMMENT ON COLUMN Organization.customer_id IS 'owner';
COMMENT ON COLUMN Organization.super_organization_id IS 'top node is null; cycle-freedom enforced in application layer';

CREATE TABLE OrganizationAddress
(
  organization_id uuid      NOT NULL,
  address_id      uuid      NOT NULL,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by      VARCHAR   NOT NULL,
  updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by      VARCHAR   NOT NULL,
  PRIMARY KEY (organization_id, address_id)
);

CREATE TABLE OrganizationType
(
  id           uuid      NOT NULL,
  default_name VARCHAR   NOT NULL,
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by   VARCHAR   NOT NULL,
  updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by   VARCHAR   NOT NULL,
  PRIMARY KEY (id)
);

COMMENT ON TABLE OrganizationType IS 'a single person, a family, a company, a corporation';
COMMENT ON COLUMN OrganizationType.default_name IS 'non-localized name of the organization type';

CREATE TABLE Person
(
  id              uuid      NOT NULL,
  name            VARCHAR   NOT NULL,
  lastname        VARCHAR   NOT NULL,
  organization_id uuid      NOT NULL,
  customer_id     uuid      NOT NULL,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by      VARCHAR   NOT NULL,
  updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by      VARCHAR   NOT NULL,
  PRIMARY KEY (id)
);

COMMENT ON TABLE Person IS 'real people';
COMMENT ON COLUMN Person.organization_id IS 'belongs to';
COMMENT ON COLUMN Person.customer_id IS 'owner; must equal Organization.customer_id (enforced in application layer)';

CREATE TABLE PersonAddress
(
  person_id  uuid      NOT NULL,
  address_id uuid      NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by VARCHAR   NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by VARCHAR   NOT NULL,
  PRIMARY KEY (person_id, address_id)
);

CREATE TABLE State
(
  id           uuid      NOT NULL,
  default_name VARCHAR   NOT NULL,
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by   VARCHAR   NOT NULL,
  updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by   VARCHAR   NOT NULL,
  PRIMARY KEY (id)
);

COMMENT ON TABLE State IS 'country-states static data table; use an ''N/A'' sentinel row for stateless countries';
COMMENT ON COLUMN State.default_name IS 'non-localized name';

-- =============================================================================
-- FOREIGN KEYS (ordered alphabetically by table, then by constraint name)
-- =============================================================================

ALTER TABLE Address
  ADD CONSTRAINT FK_Country_TO_Address
    FOREIGN KEY (country_id)
    REFERENCES Country (id);

ALTER TABLE Address
  ADD CONSTRAINT FK_Customer_TO_Address
    FOREIGN KEY (customer_id)
    REFERENCES Customer (id);

ALTER TABLE Address
  ADD CONSTRAINT FK_State_TO_Address
    FOREIGN KEY (state_id)
    REFERENCES State (id);

ALTER TABLE AddressAddressType
  ADD CONSTRAINT FK_Address_TO_AddressAddressType
    FOREIGN KEY (address_id)
    REFERENCES Address (id);

ALTER TABLE AddressAddressType
  ADD CONSTRAINT FK_AddressType_TO_AddressAddressType
    FOREIGN KEY (address_type_id)
    REFERENCES AddressType (id);

ALTER TABLE Organization
  ADD CONSTRAINT FK_Customer_TO_Organization
    FOREIGN KEY (customer_id)
    REFERENCES Customer (id);

ALTER TABLE Organization
  ADD CONSTRAINT FK_Organization_TO_Organization
    FOREIGN KEY (super_organization_id)
    REFERENCES Organization (id);

ALTER TABLE Organization
  ADD CONSTRAINT FK_OrganizationType_TO_Organization
    FOREIGN KEY (organizationtype_id)
    REFERENCES OrganizationType (id);

ALTER TABLE OrganizationAddress
  ADD CONSTRAINT FK_Address_TO_OrganizationAddress
    FOREIGN KEY (address_id)
    REFERENCES Address (id);

ALTER TABLE OrganizationAddress
  ADD CONSTRAINT FK_Organization_TO_OrganizationAddress
    FOREIGN KEY (organization_id)
    REFERENCES Organization (id);

ALTER TABLE Person
  ADD CONSTRAINT FK_Customer_TO_Person
    FOREIGN KEY (customer_id)
    REFERENCES Customer (id);

ALTER TABLE Person
  ADD CONSTRAINT FK_Organization_TO_Person
    FOREIGN KEY (organization_id)
    REFERENCES Organization (id);

ALTER TABLE PersonAddress
  ADD CONSTRAINT FK_Address_TO_PersonAddress
    FOREIGN KEY (address_id)
    REFERENCES Address (id);

ALTER TABLE PersonAddress
  ADD CONSTRAINT FK_Person_TO_PersonAddress
    FOREIGN KEY (person_id)
    REFERENCES Person (id);

-- =============================================================================
-- INDEXES ON FOREIGN KEY COLUMNS (ordered alphabetically by table)
-- PostgreSQL does NOT auto-create indexes for FK columns (only for the PK it
-- references). Without these, every join and every parent-delete/update FK
-- check degrades to a sequential scan.
--
-- For composite-PK junction tables the leading PK column is already indexed by
-- the PK; the extra index below covers the *trailing* column for reverse lookups.
-- =============================================================================

CREATE INDEX IX_Address_country_id  ON Address (country_id);
CREATE INDEX IX_Address_customer_id ON Address (customer_id);
CREATE INDEX IX_Address_state_id    ON Address (state_id);

CREATE INDEX IX_AddressAddressType_address_id  ON AddressAddressType (address_id); -- junction trailing column

CREATE INDEX IX_Organization_customer_id           ON Organization (customer_id);
CREATE INDEX IX_Organization_organizationtype_id   ON Organization (organizationtype_id);
CREATE INDEX IX_Organization_super_organization_id ON Organization (super_organization_id);

CREATE INDEX IX_OrganizationAddress_address_id ON OrganizationAddress (address_id); -- junction trailing column

CREATE INDEX IX_Person_customer_id     ON Person (customer_id);
CREATE INDEX IX_Person_organization_id ON Person (organization_id);

CREATE INDEX IX_PersonAddress_address_id ON PersonAddress (address_id); -- junction trailing column

-- =============================================================================
-- updated_at MAINTENANCE (within-row concern → safe to keep in the DB)
-- Keeps updated_at authoritative regardless of which write path touches the row.
-- Triggers ordered alphabetically by table.
-- =============================================================================

CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at := CURRENT_TIMESTAMP;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_address_updated_at             BEFORE UPDATE ON Address             FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_addressaddresstype_updated_at  BEFORE UPDATE ON AddressAddressType  FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_addresstype_updated_at         BEFORE UPDATE ON AddressType         FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_country_updated_at             BEFORE UPDATE ON Country             FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_customer_updated_at            BEFORE UPDATE ON Customer            FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_externalreference_updated_at   BEFORE UPDATE ON ExternalReference   FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_organization_updated_at        BEFORE UPDATE ON Organization        FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_organizationaddress_updated_at BEFORE UPDATE ON OrganizationAddress FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_organizationtype_updated_at    BEFORE UPDATE ON OrganizationType    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_person_updated_at              BEFORE UPDATE ON Person              FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_personaddress_updated_at       BEFORE UPDATE ON PersonAddress       FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_state_updated_at               BEFORE UPDATE ON State               FOR EACH ROW EXECUTE FUNCTION set_updated_at();

