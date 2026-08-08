# Customer MDM Editor

Three-tier editor for the Customer MDM master data (see `../extensible-customer-database.sql`).

```
web/  Angular 22 + Material SPA        (:4200)  ── talks only to ──┐
bff/  NestJS Backend-for-Frontend      (:3000)  ── proxies/aggregates ──┐
api/  Spring Boot REST API + Postgres  (:8081)  ── owns rules + persistence
```

## Documents
* `requirements.adoc` — the 10 functional requirements (R-01..R-10).
* `docs/architecture.adoc` — technical architecture.
* `docs/backlog.adoc` — delivery backlog (what is implemented / stubbed).

## Authorization is intentionally STUBBED
Per the assignment, permission enforcement is **not** active, but every enforcement point is
in place and greppable:

```bash
grep -rn "PERMISSION-CHECK" api bff web
```

* **API**: `security/PermissionChecker` (interface) + `AllowAllPermissionChecker` (allow-all).
  Services call `permissions.require(action, scope)` before every mutation.
* **BFF**: global `PermissionGuard` (allow-all).
* **Web**: `PermissionService.can()`, `authGuard`, and the `*hasPermission` directive.

To switch authorization on: provide a real `PermissionChecker` bean (API), implement the
`PermissionGuard` (BFF) and `PermissionService` (Web). No other code needs to change.

## Run (local)

```bash
# 1) Database
cd api && docker compose up -d

# 2) REST API (:8081) — runs Flyway migrations V1 (DDL) + V2 (editor additions)
mvn spring-boot:run

# 3) BFF (:3000)
cd ../bff && npm install && npm run start:dev

# 4) Web (:4200, proxies /api and /bff to the BFF)
cd ../web && npm install && npm start
```

## Notes
* Optimistic concurrency via a `version` column (HTTP 409 on conflict).
* Cross-table invariants (tenant consistency, org-tree cycle-freedom) are enforced in the API
  service layer — see `../PERFORMANCE_CONSIDERATIONS.md` for the rationale.
* Errors use RFC-7807 `application/problem+json`.

