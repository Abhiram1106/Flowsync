# FlowSync

FlowSync is a Java/Spring Boot and React web platform for GitHub Actions run monitoring, event history and real-time alerts. This repository is the cumulative five-delivery source project; it is not an Android application.

## Problem

Workflow failures are difficult to follow across repositories and environments. FlowSync keeps project ownership, execution records, repeated-failure incidents and recovery notifications in one inspectable workspace. Every live metric comes from persisted events; missing samples remain unavailable.

## Features

- **CORE:** JWT registration/login/me, ADMIN/USER roles, owned projects and pipelines, per-pipeline encrypted credentials, GitHub HMAC and direct token ingress, unique run identity/delivery dedupe, Mongo run/log persistence, filtered history/latest status, plain WebSocket alerts, health/OpenAPI and gated development seeds.
- **EXTENDED:** React public site and workspace, light/dark/system appearance, dashboard/environment analytics, incidents/recovery/long-running alerts, notification centre, comparison/search/command palette, webhook inspector, admin/audit/system health, rate limits, correlation logs, frontend tests, Docker and CI.

## Architecture

```mermaid
flowchart TD
  G["GitHub Actions"] --> W["Signed webhook / token report"]
  W --> B["Spring Boot modular monolith"]
  B --> M["MongoDB replica set"]
  B --> N["Persisted operational effects"]
  N --> WS["Plain WebSocket"]
  R["React SPA"] -->|REST| B
  WS --> R
```

## Stack

Java 21, Maven 3.9, Spring Boot 3.5.16, MongoDB 7, Spring Security/Data/Validation/WebSocket, JJWT, Bucket4j, springdoc. React 18, TypeScript 5 strict, Vite 5, MUI 5/Emotion, TanStack Query 5, Axios, Zustand, React Hook Form/Zod, Recharts/date-fns/Lucide. Exact frontend pins are in package.json and package-lock.json. JUnit/Mockito/Testcontainers and Vitest/RTL/MSW provide tests.

## Screenshots

No screenshots are fabricated. Intended filenames under docs/images/: dashboard-dark.png, projects-light.png, pipeline-details.png, incident-detail.png, webhook-deliveries.png. See [capture guidance](docs/images/README.md). Visual verification was not completed; the user requested no further preview work.

## Structure

| Directory | Purpose |
|---|---|
| backend/src/main/java/com/flowsync | Modular domain services, security, controllers and persistence |
| backend/src/test | Unit and Mongo/WebSocket integration suites |
| frontend/src/api and types | Typed envelope/API contracts |
| frontend/src/pages and features | Public and protected UI flows |
| frontend/src/components, theme, hooks | Reusable accessible controls and presentation |
| frontend/src/test | Test-only fixtures and MSW handlers |
| docker and scripts | Replica startup, source check and smoke check |
| examples | Monitored-repository GitHub Actions workflow |
| docs | Architecture, API/database, security, analytics, operations and validation |

## Prerequisites

JDK 21, Maven 3.9, Node 20/npm, Docker with Compose v2, and an HTTPS edge or local tunnel. Backend transactions require a Mongo replica set, not a standalone server. CI can run Testcontainers without application secrets. Current frontend execution was on Node 24; the supplied CI/build images target the requested Node 20 and still need their own run.

## Local setup

For the simplest end-to-end setup, use Docker below. For separate development, start a reachable MongoDB 7 replica-set primary, inject backend/.env.example through your shell or IDE, run mvn -B verify then mvn spring-boot:run in backend/. Spring Boot does not load dotenv automatically.

In frontend/, run npm ci, copy .env.example to .env.local, configure your real backend API/WS addresses, then npm run dev. A trusted HTTPS development proxy is required for the Secure refresh cookie. Never weaken the cookie or TLS checks just to use plain HTTP. The production build assumes same-origin nginx API/WS proxying.

## Environment variables

Copy examples and replace configuration values locally; do not commit .env. Generate JWT_SECRET and WEBHOOK_ENCRYPTION_KEY independently with openssl rand -base64 32. Use openssl rand -hex 24 for a URI-safe Mongo password and openssl rand -base64 48 for the replica key. Examples contain no real secrets. Missing/placeholder signing or encryption values fail startup.

| Variable | Required | Example/default | Description |
|---|---|---|---|
| COMPOSE_PROJECT_NAME | Conditional / optional | flowsync | Compose resource-name prefix |
| SPRING_PROFILES_ACTIVE | Conditional / optional | docker | Use docker in Compose; dev only for controlled local development |
| BACKEND_PORT | Conditional / optional | 8080 | Loopback host API port |
| FRONTEND_PORT | Conditional / optional | 8081 | Loopback nginx host port |
| MONGO_DATABASE | Conditional / optional | flowsync_db | Application database name |
| MONGO_USERNAME | Yes | Must supply | Mongo bootstrap username; never use the example value |
| MONGO_PASSWORD | Yes | Must supply | Mongo password; URI-encode when used in MONGODB_URI |
| MONGO_REPLICA_SET | Conditional / optional | rs0 | Replica-set name shared by Mongo and URI |
| MONGO_REPLICA_KEY | Yes | Must supply | Base64 replica-member authentication key |
| MONGODB_URI | Yes | Must supply | Mongo connection string; replicaSet and authSource must match |
| JWT_SECRET | Yes | Must supply | Independent random base64 signing key, at least 32 decoded bytes |
| JWT_EXPIRATION_MS | Conditional / optional | 900000 | Access-token lifetime, default 15 minutes |
| REFRESH_TOKEN_EXPIRATION_MS | Conditional / optional | 604800000 | Absolute refresh-family lifetime, default seven days |
| WEBHOOK_ENCRYPTION_KEY | Yes | Must supply | Independent base64 32-byte AES-GCM key |
| GITHUB_WEBHOOK_SECRET | Conditional / optional | empty | Reserved legacy variable, not used to bypass per-pipeline verification |
| PUBLIC_BASE_URL | Yes | https://localhost:8443 | External HTTPS origin used for generated webhook URLs |
| CORS_ALLOWED_ORIGINS | Yes | https://localhost:8443 | Exact comma-separated trusted frontend origins |
| SERVE_HTTPS | Conditional / optional | true | HSTS policy switch; does not provision TLS |
| SEED_DEMO_DATA | Conditional / optional | false | Enable seed only with dev profile; docker profile forces false |
| SEED_ADMIN_EMAIL | Conditional / optional | empty | Dev seed administrator email |
| SEED_ADMIN_PASSWORD | Conditional / optional | empty | Dev seed administrator password, never logged |
| SEED_USER_EMAIL | Conditional / optional | empty | Dev seed user email |
| SEED_USER_PASSWORD | Conditional / optional | empty | Dev seed user password, never logged |
| WEBHOOK_AUDIT_RETENTION_DAYS | Conditional / optional | 30 | Webhook audit TTL retention |
| LOG_LEVEL | Conditional / optional | INFO | Application log threshold; never enables secret logging |
| VITE_API_BASE_URL | Conditional / optional | /api | Browser API base; /api for same-origin proxy |
| VITE_WS_URL | Conditional / optional | empty | Empty derives ws/wss from current origin |
| VITE_REPOSITORY_URL | Conditional / optional | empty | Optional HTTPS source link; absent disables GitHub control with explanation |
| FLOWSYNC_SMOKE_URL | Conditional / optional | empty | Export HTTPS origin when running smoke-compose.sh |
| SERVER_PORT | Conditional / optional | 8080 | Backend process listen port |

## Docker setup

1. Copy root .env.example to .env and fill credentials plus HTTPS PUBLIC_BASE_URL/CORS_ALLOWED_ORIGINS.
2. Make MONGODB_URI match the configured database credentials and replica set.
3. Run docker compose config --quiet, then docker compose up --build -d --wait.
4. Put trusted HTTPS in front of 127.0.0.1:8081; for local testing, ngrok http 8081 provides an HTTPS tunnel. Set the backend public origin and allowed origin to the tunnel URL, recreate backend and open that HTTPS address.
5. Run the non-destructive health/unauthenticated smoke check described in docs/deployment.md.

No container or public deployment was executed in this environment. The Compose file is supplied and statically validated, not claimed runtime-tested. The Mongo single-member replica set enables transactions but is not high availability. The named volume persists data; do not use down -v on an installation you need to retain.

## Authentication and authorization

Access JWTs live in memory for 15 minutes. Refresh credentials are hashed on the server and rotated through an HttpOnly/Secure/Strict cookie with a seven-day absolute family lifetime. Logout revokes the family and clears browser query state. The first-ever account becomes ADMIN; later accounts USER. Only server-side ownership/permission checks enforce authorization; inaccessible resources return 404, admin-role violations 403. See [security](docs/security.md).

## API and WebSocket integration

Open /swagger-ui.html on your configured installation for OpenAPI, or read [API mapping](docs/api.md). JSON envelopes preserve success/message/data/timestamp and safe error correlation IDs. History is zero-based paginated with bounded filters.

The browser requests a one-use 60-second ticket, connects to /ws/alerts and subscribes to authorized projects/pipelines. There is one shared native socket, heartbeat/reconnect backoff and a manual retry after ten failures. See [protocol](docs/websocket.md). Persisted notifications survive disconnected clients; no socket replay guarantee is made.

## GitHub Actions and webhook setup

Create project → register pipeline → save credentials once → configure GitHub JSON workflow_run webhook using the shown URL and secret → trigger a real workflow. Copy examples/flowsync-demo-ci.yml into the monitored repository. For fallback reporting, set its FLOWSYNC_INGEST_URL repository variable and FLOWSYNC_INGEST_TOKEN secret. These are GitHub repository settings, not backend environment secrets. See [GitHub and ngrok instructions](docs/github-actions.md).

## Tests and builds

Frontend: npm ci; npm run lint; npm run typecheck; npm run test -- --run; npm run build. Backend: mvn -B verify. Source check: node scripts/check-consistency.mjs. CI defines both suites and Docker image builds without deploying. See [testing](docs/testing.md) and [validation report](docs/validation-report.md).

Executed frontend evidence: 29 tests/12 suites, strict TypeScript, zero-warning lint and production bundle passed. Backend tests and Compose startup remain unverified. [Frontend validation](docs/frontend-validation.md) records the exact limits and dependency findings.

## Deployment and security

Follow [deployment](docs/deployment.md), use HTTPS/WSS and explicit origins, keep signing/encryption keys outside source, and test database backup restoration. Review the remaining six frontend audit findings under the requested version constraints before exposing the product publicly. This project is not presented as a security-certified production release.

## Troubleshooting

Use [symptom/cause/fix guidance](docs/troubleshooting.md). Supply only safe correlation IDs and redacted reproductions when reporting errors. Never send JWTs, cookies, signing secrets or HMAC headers.

## Known limitations

Single backend instance for in-memory rate/ticket/socket structures; single GitHub provider; no organizations/teams or email/Slack delivery; webhook metadata logs rather than GitHub console streaming; no offline persistent database; dashboard live scope limited to 19 projects with a visible notice; median/health calculations require real samples; no immutable per-attempt run history; large cascades and portfolio rollups require scale testing. Shared upstream proxy IPs may share rate buckets. Docker/CI/runtime acceptance still requires execution on a configured machine.

## Demo and future work

The [operator guide](docs/operator-guide.md) contains the five-minute walkthrough with setup prerequisites and realistic runner-timing limits. Only after the current gates are resolved should optional work add organizations, other providers, notification transports, durable multi-instance delivery or measured aggregate optimization. MIT license is included in LICENSE.
