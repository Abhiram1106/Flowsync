# Architecture

FlowSync is a modular monolith. Java owns authentication, authorization, persistence, ingestion and analytics. React owns presentation and temporary interaction state. MongoDB is never reachable directly from the browser.

## Feature scope

| Scope | Modules and behavior |
|---|---|
| CORE | Register/login/me, JWT ADMIN/USER access, ownership-scoped project CRUD, pipeline registration and encrypted credentials, both GitHub/compact ingress paths, run/log persistence, latest status/history/filtering, signed delivery audit/dedupe, plain WebSocket alerts, health, OpenAPI, dev-only seed. |
| EXTENDED | React public site and workspace, dashboard/environment rollups, search/command palette, deterministic analytics, incidents/recovery/long-running detection, notification centre, admin/audit/system-health, rate limiting/correlation logging, frontend tests and three-service Docker/CI. |

## System

```mermaid
flowchart TD
  G["GitHub Actions"] -->|HMAC or ingest token| W["Webhook controllers"]
  W --> I["Shared ingestion service"]
  I --> M["MongoDB replica set"]
  I --> E["Persisted pending effects"]
  E --> N["Incidents and notifications"]
  N --> B["Bounded WebSocket broadcast"]
  B --> R["React workspace"]
  R -->|Bearer REST and refresh cookie| A["Spring Security and API"]
  A --> M
```

## Boundaries

- auth/security: BCrypt, JWT, rotated refresh families and ResourceAccessGuard. Every ownership decision is centralized.
- project/pipeline: writes and versioned resource locks; cascade deletion transactions.
- run: normalized ingestion, transition policy, query service, pure analytics calculator and pending-effects recovery.
- webhook: raw bytes, signature/token verification, candidate lookup, delivery audit and replay protection.
- incident/notification/audit: persisted operational effects. Broadcast happens after their transaction commits.
- websocket/alert: consumed tickets, authorized subscriptions, bounded sessions and fan-out.
- dashboard/search/admin: ownership-filtered read models and administrator controls.
- frontend api/types: exact DTO contracts; server state belongs to TanStack Query.
- frontend store: auth, theme, connection state and command palette only. Forms remain local and validated by Zod plus server Bean Validation.

## Request and failure flow

```mermaid
flowchart TD
  UI["React query or mutation"] --> AX["Axios bearer interceptor"]
  AX --> SEC["Rate, JWT and ownership checks"]
  SEC --> SVC["Domain service"]
  SVC --> DB["MongoDB transaction or query"]
  DB --> DTO["Safe DTO envelope"]
  DTO --> UI
  SEC --> ERR["Central error envelope"]
  SVC --> ERR
  ERR --> UI
  AX -->|401, once| REF["Single-flight refresh"]
  REF -->|Failure| OUT["Clear session and cached data"]
```

No Kafka, Redis, microservices or hosted tracing platform is required. In-memory tickets, rate limits and socket state limit the supported topology to one backend instance. Indexed per-resource rollups are intentionally simple; large portfolios require query-plan measurement before scaling.

Run state machine:

```mermaid
stateDiagram-v2
  [*] --> QUEUED
  QUEUED --> IN_PROGRESS
  QUEUED --> SUCCESS
  QUEUED --> FAILED
  IN_PROGRESS --> SUCCESS
  IN_PROGRESS --> FAILED
  IN_PROGRESS --> CANCELLED
  QUEUED --> SKIPPED
  UNKNOWN --> IN_PROGRESS
  UNKNOWN --> SUCCESS
  UNKNOWN --> FAILED
```

The provider can deliver terminal states without intermediate frames. Same-attempt terminal rewrites, stale timestamps and lower attempts are rejected as no-op transitions. Higher attempts update the same run identity. The diagram shows common transitions, not a requirement to receive every stage.

See decisions.md for R1–R10 and implementation ADRs; analytics.md for exact formulas.

