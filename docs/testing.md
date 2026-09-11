# Testing and evidence

## Commands

- backend/: mvn -B verify — JUnit/Mockito unit tests plus Failsafe *IT integration suites.
- frontend/: npm ci; npm run lint; npm run typecheck; npm run test -- --run; npm run build.
- repository root: node scripts/check-consistency.mjs.
- configured Docker installation: docker compose up --build -d --wait; FLOWSYNC_SMOKE_URL=https://actual-origin bash scripts/smoke-compose.sh.

Backend tests use Testcontainers MongoDB, not an application database. Docker must run and images must be downloadable. Java must be 21; the Maven enforcer intentionally rejects Java 17.

## Coverage map

| Behavior | Evidence |
|---|---|
| Status, HMAC, encryption, JWT, slug, redaction, transitions, analytics | backend/src/test/java/com/flowsync/unit |
| Auth, refresh, role rejection, ownership, CRUD and one-time secrets | integration/AuthIT, OwnershipIT, ProjectPipelineIT, AdminSecurityIT |
| Signed ingress, duplicates, queued-to-terminal identity, run queries | integration/WebhookIT, RunQueriesIT |
| Incident thresholds, notifications, aggregates | integration/IncidentNotificationIT, AggregatesIT |
| Real socket ticket/subscribe/webhook event | integration/WebSocketIT |
| Rate and body/security controls | integration/SecurityControlsIT |
| Login/register, return destination, ADMIN gate | frontend/src/test/auth.test.tsx, routes.test.tsx |
| Four dashboard states and status accessibility text | dashboard.test.tsx, statusBadges.test.tsx |
| Filters, notifications, incidents, keyboard search | runFilters.test.tsx, notifications.test.tsx, incidents.test.tsx, commandPalette.test.tsx |
| Backoff, replay, parsing, session race, resource creation | websocket.test.ts, contracts.test.ts, session.test.ts, resources.test.tsx |

Frontend mocks exist only under src/test and are not imported by the production bundle. The public product preview contains explicitly labelled examples, not a mock repository.

Executed frontend result: 12 suites and 29 tests passed, strict typecheck/lint/build passed. DOM tests cannot certify browser rendering, layout contrast, screen-reader behavior or actual cookie/WebSocket integration.

Backend source parsing passed earlier, but Java 21/Maven/Docker execution was not available. No backend unit/integration runtime result is claimed. The operator must run these gates before deployment. The user's latest direction delegates remaining debugging and prohibits visual previews; no further visual testing was attempted.

