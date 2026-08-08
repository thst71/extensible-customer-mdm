# BFF (NestJS)

Backend-for-Frontend: the single boundary the SPA talks to. Aggregates screen data and hosts
the (stubbed) authorization guard.

```bash
npm install
npm run start:dev   # :3000
```

Environment:
* `API_BASE_URL` (default `http://127.0.0.1:8081`)
* `WEB_ORIGIN` (default `http://localhost:4200`)
* `BFF_PORT` (default `3000`)

Endpoints:
* `GET /bff/workspace/:customerId` — aggregated customer workspace.
* `ALL /api/*` — generic proxy to the REST API (forwards `X-Actor`).

PERMISSION-CHECK: `src/security/permission.guard.ts` (global guard, allow-all).

