-- =============================================================================
-- V3 — Seed starter reference/master data (R-03)
--   Without at least one OrganizationType a steward cannot create an
--   Organization (and therefore no Person). This seeds a usable baseline of
--   organization types, address types, a few countries and states.
--   Fixed UUIDs + ON CONFLICT DO NOTHING keep this migration idempotent.
-- =============================================================================

-- Organization types --------------------------------------------------------
INSERT INTO OrganizationType (id, default_name, created_by, updated_by) VALUES
  ('00000000-0000-0000-0001-000000000001'::uuid, 'Headquarters', 'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0001-000000000002'::uuid, 'Subsidiary',   'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0001-000000000003'::uuid, 'Branch',       'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0001-000000000004'::uuid, 'Department',   'SYSTEM', 'SYSTEM')
ON CONFLICT DO NOTHING;

-- Address types -------------------------------------------------------------
INSERT INTO AddressType (id, default_name, created_by, updated_by) VALUES
  ('00000000-0000-0000-0002-000000000001'::uuid, 'Billing',   'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0002-000000000002'::uuid, 'Shipping',  'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0002-000000000003'::uuid, 'Head Office', 'SYSTEM', 'SYSTEM')
ON CONFLICT DO NOTHING;

-- Countries -----------------------------------------------------------------
INSERT INTO Country (id, iso_code, default_name, created_by, updated_by) VALUES
  ('00000000-0000-0000-0003-000000000001'::uuid, 'DEU', 'Germany',        'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0003-000000000002'::uuid, 'USA', 'United States',  'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0003-000000000003'::uuid, 'GBR', 'United Kingdom', 'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0003-000000000004'::uuid, 'FRA', 'France',         'SYSTEM', 'SYSTEM')
ON CONFLICT DO NOTHING;

-- States (kept generic; real projects would seed per-country subdivisions) ---
INSERT INTO State (id, default_name, created_by, updated_by) VALUES
  ('00000000-0000-0000-0004-000000000001'::uuid, 'Bavaria',        'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0004-000000000002'::uuid, 'Berlin',         'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0004-000000000003'::uuid, 'California',     'SYSTEM', 'SYSTEM'),
  ('00000000-0000-0000-0004-000000000004'::uuid, 'Greater London', 'SYSTEM', 'SYSTEM')
ON CONFLICT DO NOTHING;

