# Operator guide

## Setup checklist

Follow README environment setup and docs/deployment.md. Supply independent signing/encryption keys; a matching Mongo replica URI; exact HTTPS public/CORS origin; and same-origin /api and /ws browser configuration. Start Compose and wait for healthy services. No secrets are preconfigured. Do not interpret a successful static source check as a running installation.

## Five-minute demonstration after setup

Before starting the clock, have a healthy backend/database/frontend, a reachable HTTPS origin, a GitHub repository with the example workflow, and access to repository webhook settings. Runner queue time may extend the demo.

| Time | Action | Expected result |
|---|---|---|
| 0:00–0:45 | Register, inspect profile, create a project | First account ADMIN; real owned project appears |
| 0:45–1:30 | Register a pipeline; save its one-time secret and ingest token | Pipeline exists; later reads expose only secret suffix |
| 1:30–2:15 | Configure GitHub JSON workflow_run webhook | GitHub delivery points to the actual HTTPS endpoint |
| 2:15–3:00 | Dispatch sample; open pipeline details with live subscription | Queued/running/terminal events persist and update live |
| 3:00–3:45 | Open run, metadata logs and GitHub external URL | Actual branch/commit/timing and event logs are visible |
| 3:45–4:30 | Filter runs; inspect delivery and notification | URL filters and persisted counts match records |
| 4:30–5:00 | Show USER admin denial, then logout | Server rejects admin API for USER; protected navigation returns to login |

For incident/recovery and analytics, prepare genuine history in advance or explicitly enable dev-profile seed data. Three completed failures followed by a success demonstrate open → acknowledged → automatically resolved. Seed demonstrations must be disclosed; never describe seeded metrics as live customer results.

## Seed path

Use SPRING_PROFILES_ACTIVE=dev and SEED_DEMO_DATA=true outside the docker profile, plus SEED_ADMIN_EMAIL/PASSWORD and SEED_USER_EMAIL/PASSWORD. Seed passwords meet the normal policy. The application emits a development banner but never prints credentials. You supply and retain the credentials. Seed documents carry seed=true and names include [Seed]. The seed is idempotent for its configured users; do not enable on a real production database. The docker profile forcibly disables seeding.

## Incident operations

```mermaid
stateDiagram-v2
  [*] --> OPEN: Failure threshold
  OPEN --> ACKNOWLEDGED: Authorized acknowledgement
  OPEN --> RESOLVED: Success or manual resolution
  ACKNOWLEDGED --> RESOLVED: Success or manual resolution
  RESOLVED --> [*]
```

Acknowledgement records actor/time, notes attribute the author, and manual resolution does not modify run status. A new streak can create a new incident after resolution. Illegal transitions return 409. Recovery uses the actual success completion minus the first failure start; incomplete timing is not invented.

## Routine operations

- Review failed deliveries by correlation ID and metadata. Correct mismatched workflow registration or rotate the signing secret when necessary.
- Rotation invalidates both old credential types; update GitHub/runner configuration immediately.
- Check admin system health for Mongo latency, sessions, subscriptions and ingestion counts. Counters reset on backend restart; delivery audit persists.
- Disable accounts when access must end; active session families and sockets are revoked.
- Back up Mongo plus the independently stored encryption key. Test restore before relying on it.
- Run the provided frontend/backend tests and consistency script before upgrades. Build both containers in CI; deploying is an operator action.

## Release gates still requiring your machine

Run Java 21 Maven verify, Docker Compose startup/smoke, actual GitHub ingestion and browser-authenticated socket flow, and review applicable dependency advisories. The user requested no further preview work and offered to handle residual debugging. That does not convert unexecuted checks into passes. See validation-report.md for exact evidence.
