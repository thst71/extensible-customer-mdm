-- =============================================================================
-- V2 — Customer MDM Editor additions
--   * optimistic-concurrency `version` column          (R-10)
--   * `active` soft-deactivate flag                    (R-01)
--   * sentinel master-data rows (Country ZZZ / State)  (R-03)
-- Applied to the mutable core + reference tables.
-- =============================================================================

ALTER TABLE Customer         ADD COLUMN version BIGINT  NOT NULL DEFAULT 0;
ALTER TABLE Organization     ADD COLUMN version BIGINT  NOT NULL DEFAULT 0;
ALTER TABLE Person           ADD COLUMN version BIGINT  NOT NULL DEFAULT 0;
ALTER TABLE Address          ADD COLUMN version BIGINT  NOT NULL DEFAULT 0;
ALTER TABLE Country          ADD COLUMN version BIGINT  NOT NULL DEFAULT 0;
ALTER TABLE State            ADD COLUMN version BIGINT  NOT NULL DEFAULT 0;
ALTER TABLE AddressType      ADD COLUMN version BIGINT  NOT NULL DEFAULT 0;
ALTER TABLE OrganizationType ADD COLUMN version BIGINT  NOT NULL DEFAULT 0;
ALTER TABLE ExternalReference ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Junction tables also carry a version for optimistic-concurrency (BaseJunction).
ALTER TABLE AddressAddressType  ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE OrganizationAddress ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE PersonAddress       ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE Customer     ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE Organization ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE Person       ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE Address      ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;

-- Sentinel master data (referenced by rows that have no real state/country).
INSERT INTO Country (id, iso_code, default_name, created_by, updated_by)
VALUES ('00000000-0000-0000-0000-0000000000ff'::uuid, 'ZZZ', 'N/A', 'SYSTEM', 'SYSTEM')
ON CONFLICT DO NOTHING;

INSERT INTO State (id, default_name, created_by, updated_by)
VALUES ('00000000-0000-0000-0000-0000000000fe'::uuid, 'N/A', 'SYSTEM', 'SYSTEM')
ON CONFLICT DO NOTHING;



