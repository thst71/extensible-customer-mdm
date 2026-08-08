# Performance considerations - app vs. db

> **Context**: Customer MDM Kernel, target DBMS **PostgreSQL**. This document evaluates
> which integrity rules should be enforced inside the database and which belong in the
> application layer, with particular focus on **cross-table invariants** (e.g.
> `Person.customer_id == Organization.customer_id`) and the self-referencing
> `Organization` hierarchy.

The guiding principle: **the more "local" a rule (one row, one column), the more clearly it
belongs in the database. The more rows, tables, or recursion a rule touches, the stronger the
case for enforcing it in the application** — with the deliberate trade-off described below.

---

## 1. Per-function analysis

Each integrity mechanism is assessed along six dimensions: the argument **for** DB
enforcement, the argument **against** it, the dominant **risk**, the **consequence** if the
rule is placed wrongly, an overall **assessment**, and the resulting **decision**.

### 1.1 Referential integrity (`FOREIGN KEY`)

| Dimension | Detail                                                                                                                     |
| :--- |:---------------------------------------------------------------------------------------------------------------------------|
| **Pro DB** | One B-tree index lookup on the parent PK (~µs). Race-condition-safe by construction. Cannot be bypassed by any write path. |
| **Con DB** | Requires an index on the referencing column; cascading rules can hide delete cost.                                         |
| **Risk** | Without a FK, orphaned references accumulate across multiple write paths.                                                  |
| **Consequence** | Broken joins, silent data loss, downstream report/ML failures discovered late.                                             |
| **Assessment** | Cheapest and safest guarantee available. No application-layer equivalent is as cheap or as safe.                           |
| **Decision** | **Database.** Model all FKs as `ALTER TABLE ... ADD CONSTRAINT`.                                                           |

### 1.2 Single-row `CHECK` (e.g. format, enum, `iso_code`)

| Dimension | Detail |
| :--- | :--- |
| **Pro DB** | Evaluated in-place, O(1), no extra table or index read. Rejects malformed data at the source. |
| **Con DB** | Rule changes require a migration; complex regexes can be hard to read. |
| **Risk** | Application-only validation is skipped by imports, admin tools, and hotfix SQL. |
| **Consequence** | Invalid values (e.g. malformed `iso_code`) persist and corrupt lookups/joins. |
| **Assessment** | Effectively free; the single most reliable place to reject garbage. |
| **Decision** | **Database.** Enforce `CHECK (iso_code ~ '^[A-Z]{3}$')` and comparable single-row checks. |

### 1.3 Uniqueness / dedup (e.g. `ExternalReference`)

| Dimension | Detail                                                                                                                     |
| :--- |:---------------------------------------------------------------------------------------------------------------------------|
| **Pro DB** | A `UNIQUE` index is the only race-free uniqueness guarantee; the index insert is required anyway.                          |
| **Con DB** | Requires a well-chosen key tuple; violations surface as constraint errors the app must handle.                             |
| **Risk** | An application dedup check is **never** race-safe (read-then-write gap).                                                   |
| **Consequence** | Duplicate cross-system mappings, ambiguous identity resolution, split records.                                             |
| **Assessment** | The classic case where only the database can be correct under concurrency.                                                 |
| **Decision** | **Database.** add unique constraints or indices (`UNIQUE (system_name, entity_type, external_id)` on `ExternalReference`). |

### 1.4 Audit trail time fields maintenance (e.g. `created_at`, `updated_at`)

| Dimension       | Detail                                                                                                                                                                                                                                                                                               |
|:----------------|:-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Pro DB**      | Within-row, deterministic BEFORE UPDATE trigger; no reliance on application discipline.                                                                                                                                                                                                              |
| **Con DB**      | A trigger frame per update; some teams prefer explicit application control. The time is database time, not application time, possibly not what is expected on async write queues. Time can change multiple times on complex application ops creating void-CDC activity. Headache for some ORM tools. |
| **Risk**        | If left to the app, some write paths forget to set it, producing inconsistent audit timestamps.                                                                                                                                                                                                      |
| **Consequence** | Unreliable "last modified" data undermines auditing and CDC ordering.                                                                                                                                                                                                                                |
| **Assessment**  | Cost is negligible (no I/O) and it closes a common application gap.                                                                                                                                                                                                                                  |
| **Decision**    | **Database (trigger).** Maintain `updated_at` via `set_updated_at()`. Check this for your use-case if using this schema. Consider adding an application scoped audit trail field.                                                                                                                    |

### 1.5 Cross-table invariants (tenant consistency)

Example: `Person.customer_id == Organization.customer_id`,
`Address.customer_id == Organization.customer_id`.

| Dimension | Detail |
| :--- | :--- |
| **Pro DB** | A `CONSTRAINT TRIGGER` guarantees the invariant across every write path. |
| **Con DB** | Adds a synchronous parent read per write; opaque to the planner (row-by-row, no batching). |
| **Risk** | Read-amplification on bulk imports (1M rows → 1M extra point lookups); write-path lock contention. |
| **Consequence** | Import throughput collapse; hidden latency in the hot write path that is hard to profile. |
| **Assessment** | The invariant is inherently global and costly *anywhere*; the question is whether the cost is controlled (app) or hidden (trigger). |
| **Decision** | **Application** (validate in the same transaction; `SELECT ... FOR UPDATE` on the parent row when strict safety is required), with an optional DB fallback report (§2). |

### 1.6 Graph invariants (org-tree cycle-freedom)

Rule: the `Organization` tree built via `super_organization_id` must remain acyclic.

| Dimension | Detail |
| :--- | :--- |
| **Pro DB** | A recursive constraint trigger can reject cycles at commit time. |
| **Con DB** | Not expressible as a simple `CHECK`; requires a recursive walk per insert/update. |
| **Risk** | Recursive triggers are expensive and hard to test; correctness needs `SERIALIZABLE` or explicit locks. |
| **Consequence** | `serialization_failure` (SQLSTATE 40001) retry storms, or serialized re-parenting hotspots. |
| **Assessment** | Global graph correctness serializes concurrent writes regardless of layer; the app can steer and scale it explicitly (advisory locks, queues). |
| **Decision** | **Application.** Recursive check before setting the parent; serialize per tenant via `pg_advisory_xact_lock(customer_id_hash)`. |

---

## 2. Optional DB fallback (defense in depth)

Where `SYSTEM_IMPORT` or foreign services write directly, a **nightly data-quality job**
(pure `SELECT`, no trigger in the hot path) can verify the cross-table invariants as a report:

```sql
-- Finds persons whose customer_id does not match their organization
SELECT p.id
FROM Person p
JOIN Organization o ON o.id = p.organization_id
WHERE p.customer_id <> o.customer_id;
```

This provides the assurance of a constraint without loading the write path; the trade-off is
*eventual* rather than *immediate* detection of inconsistencies.

---

## 3. Decision heuristic

1. **Does the rule affect exactly one row?** → Database (`CHECK` / `NOT NULL`), always.
2. **Is it referential integrity?** → Database (`FK` + index), always.
3. **Must something be unique?** → Database (`UNIQUE`), always (application dedup is race-prone).
4. **Does the rule span multiple rows/tables or recursion?**
   - Rarely written, critical → Application + advisory lock / `FOR UPDATE`.
   - Frequently written, high throughput → Application + optimistic concurrency + DB fallback report.
   - Never: a naive application check without a lock that assumes no concurrency.

---

## 4. Summary

| Rule type | Recommended location | Rationale (short) |
| :--- | :--- | :--- |
| Referential integrity (FK) | **Database** | Practically free, race-safe, cannot be bypassed. |
| Single-row CHECK (format, enum, `iso_code`) | **Database** | O(1), no extra reads, rejects bad data at the source. |
| Unique / dedup (`ExternalReference`) | **Database** | Only a `UNIQUE` index is race-free; app checks never are. |
| `updated_at` maintenance | **Database (trigger)** | Within-row, deterministic, no reliance on app discipline. |
| Cross-table invariants (tenant consistency) | **Application** (+ optional DB fallback) | DB-side only via triggers/serializable → contention & lock cost. |
| Graph invariants (org-tree cycle-freedom) | **Application** | Expressible in SQL only via recursive per-write triggers → expensive. |

**Bottom line:** cross-table invariants belong in the application here — but "application-side"
does **not** mean "just a `SELECT` beforehand". It means deliberate concurrency handling
(locks / isolation) plus a DB-side safety net for the write paths you do not control. The
database remains responsible for what it does best and cheapest: FK, CHECK, UNIQUE.

