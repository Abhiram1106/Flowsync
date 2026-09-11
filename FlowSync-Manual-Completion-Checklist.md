# FlowSync — Manual completion and deployment checklist

Reviewed against **FlowSync-Batch-05.zip**, the cumulative final source delivery, on 2026-09-11.

**Source delivery is complete; production acceptance is not.** This checklist covers the known configuration requirements, observed source issues, and unexecuted acceptance gates in that delivery. Backend compilation, Docker startup and real end-to-end execution were not performed. Consequently, nobody can honestly guarantee that every future compiler/runtime fix is already listed. Close the gates below before treating the application as deployable.

All paths are relative to the extracted `flowsync/` repository. Line numbers in the appendices refer to the delivered files, before your edits. Keep your own changes in version control. This document does not modify the ZIP or fix the application for you.

## 1. Start here — required completion order

- [ ] Extract **Batch 05 only** into a fresh folder; do not overlay older batches. It already contains the earlier work.
- [ ] Preserve an untouched copy of the ZIP and create a working Git branch.
- [ ] Install/verify Java 21, Maven 3.9, Docker Engine/Desktop with Compose v2, Node/npm compatible with the pinned frontend, Git, Python 3 and curl. OpenSSL is useful for secret generation. On Windows use WSL2 or equivalent shell support for the supplied shell scripts.
- [ ] Verify Docker is running and accessible to Testcontainers. Mongo tests require containers, not just an installed Docker executable.
- [ ] Run backend compilation and all tests; fix actual failures rather than disabling tests.
- [ ] Supply all mandatory environment values below and configure a Mongo replica-set primary.
- [ ] Resolve the known dependency findings and logout failure handling before public release.
- [ ] Configure trusted HTTPS, same-origin REST and WebSocket routing, and proxy trust.
- [ ] Build/start the three containers, bootstrap your administrator privately, and run the full real integration checklist.
- [ ] Configure your real GitHub repository and webhook; confirm actual deliveries.
- [ ] Complete browser, security, backup/restore and operational checks. Record evidence and remaining exceptions.

## 2. What was and was not verified

| Area | Delivered evidence | Still your responsibility |
|---|---|---|
| Frontend | 29 tests in 12 suites; lint, strict TypeScript and production bundle passed | Re-run on your supported runtime and against the real backend |
| Backend | Source and syntax review; test suites supplied | Java 21 compilation, Spring startup, every unit/integration test |
| Contracts | Ten principal DTO field sets checked | All endpoints, enum/nullability/error behavior and browser integration |
| Docker/CI | Files and YAML syntax reviewed | Image builds, Compose interpolation/health/startup and an actual CI run |
| Security | Controls implemented in source | Runtime enforcement, dependency remediation, deployment trust and secrets |
| Browser | No completed visual/accessibility review | Keyboard, responsive, both themes and actual cookie/socket behavior |

The recorded frontend audit had **six findings: one high and five moderate**. This is historical evidence, not a fresh vulnerability assessment. Review `docs/validation-report.md` and `docs/frontend-validation.md` alongside this checklist.

## 3. Environment files — where configuration actually goes

- [ ] For Compose: copy root `.env.example` to root `.env`; edit the copy, not the example. Compose reads it for interpolation.
- [ ] For a separately launched backend: inject values from `backend/.env.example` through your IDE or process environment. **Spring Boot does not automatically read `.env`.** Merely copying that file is insufficient.
- [ ] For standalone Vite: copy `frontend/.env.example` to `frontend/.env.local`. Restart Vite after changes.
- [ ] For frontend Docker builds: set root `VITE_*` values and **rebuild the frontend image**. These are baked into JavaScript; restarting the container does not replace them.
- [ ] Never put passwords, JWT signing material or webhook tokens into any `VITE_*` variable. They are browser-visible.
- [ ] Keep private env files out of Git, shared screenshots, support tickets, shell tracing and CI artifacts. Avoid printing expanded `docker compose config` with real secrets; use `config --quiet`.

### 3.1 Every variable and its required action

| Variable | Manual action / accepted meaning |
|---|---|
| `COMPOSE_PROJECT_NAME` | Choose a stable installation name; changing it changes resource/volume names and can appear to lose data. |
| `SPRING_PROFILES_ACTIVE` | Standalone: `dev` only for development. Compose explicitly sets `docker`; editing the root value alone does not override that. |
| `SERVER_PORT` | Standalone backend listener, default 8080. Do not change internal container ports without updating proxy and health checks. |
| `BACKEND_PORT` | Select free loopback host port, default 8080; not the internal server port. |
| `FRONTEND_PORT` | Select free loopback host port, default 8081; point your TLS edge/tunnel here. |
| `MONGO_DATABASE` | Choose database name and match the URI. |
| `MONGO_USERNAME` | Replace bootstrap username. Create a separate least-privilege application user before production. |
| `MONGO_PASSWORD` | Replace with strong random password. Raw value is used for Mongo initialization; URI user/password components must be percent-encoded if necessary. A random hex password avoids encoding ambiguity. |
| `MONGO_REPLICA_SET` | Default `rs0`; must match initialized replica-set name and URI query parameter. |
| `MONGO_REPLICA_KEY` | Generate replica-member authentication key; preserve securely. Not the JWT or AES key. |
| `MONGODB_URI` | Set reachable host, actual credentials, database, correct `authSource` and `replicaSet`. Compose host is `mongodb:27017`, not localhost. For a managed database follow its supplied topology/TLS URI. |
| `JWT_SECRET` | Independent cryptographically random base64 signing key with at least 32 decoded bytes; replace the example. Missing/example values block startup. |
| `JWT_EXPIRATION_MS` | Keep 900000 unless deliberately changing access lifetime; update tests/docs for changes. |
| `REFRESH_TOKEN_EXPIRATION_MS` | Keep 604800000 unless deliberately changing seven-day family lifetime. |
| `WEBHOOK_ENCRYPTION_KEY` | Independent base64 key of exactly 32 decoded bytes. Preserve with backups; replacing it blindly makes existing pipeline secrets undecryptable. |
| `GITHUB_WEBHOOK_SECRET` | Leave empty. Reserved/unused legacy variable; does not replace per-pipeline secrets and is not a required GitHub API key. |
| `PUBLIC_BASE_URL` | Actual external HTTPS origin, e.g. your own domain or tunnel origin; not `/api`, not a local address GitHub cannot reach. |
| `CORS_ALLOWED_ORIGINS` | Exact trusted frontend origin(s), comma separated. Include correct scheme and port; no wildcards or URL paths. |
| `SERVE_HTTPS` | Keep true for deployment. This enables policy; it does **not** install a certificate or make nginx listen on TLS. |
| `SEED_DEMO_DATA` | Keep false except isolated dev demonstrations. Docker profile forces it false. |
| `SEED_ADMIN_EMAIL` | Only required for enabled isolated dev seed; use an explicitly test-only account. |
| `SEED_ADMIN_PASSWORD` | Only for enabled dev seed; satisfy normal password policy, retain privately. |
| `SEED_USER_EMAIL` | Only for enabled dev seed; distinct test user. |
| `SEED_USER_PASSWORD` | Only for enabled dev seed; satisfy policy, retain privately. |
| `WEBHOOK_AUDIT_RETENTION_DAYS` | Default 30. Changing an existing TTL index may require a controlled index migration; do not assume restart updates its options. |
| `LOG_LEVEL` | Normally INFO. Debugging must never enable credential/payload leakage. |
| `VITE_API_BASE_URL` | Prefer `/api` with same-origin nginx. Standalone development needs a working proxy or an explicit reachable HTTPS API address. |
| `VITE_WS_URL` | Prefer empty for same-origin ws/wss derivation. If set, use the actual WS origin expected by the client; do not append the endpoint twice. |
| `VITE_REPOSITORY_URL` | Optional real HTTPS repository URL. Empty intentionally disables the GitHub source-link control with an explanation. Set it to make that link usable. |
| `FLOWSYNC_SMOKE_URL` | Export actual external HTTPS origin in the shell running the smoke script. Root `.env` is not automatically exported to arbitrary shell commands. |

Generate independent values locally: `openssl rand -base64 32` separately for JWT and AES; `openssl rand -hex 24` for a URI-safe Mongo password; `openssl rand -base64 48` for the replica key. Store results privately. Do not reuse keys or paste them into application source.

## 4. MongoDB — mandatory topology and data work

- [ ] Use MongoDB 7 with an initialized writable replica-set primary. A plain standalone `mongod` does not support the transactions used here.
- [ ] Ensure every hostname advertised by the replica set is reachable from the backend. The Compose member advertises `mongodb:27017`; a backend launched on your host cannot automatically resolve that name.
- [ ] Do not expect host access to Compose Mongo: no Mongo host port is published. If needed for development, use a carefully scoped override and correct member addressing; do not publicly expose it.
- [ ] Wait for Mongo primary health before diagnosing backend connection failures. Inspect redacted logs for authentication, key-file permissions and replica initialization failures.
- [ ] On first deployment create a database-scoped application account, configure its correct `authSource`, and use that account in `MONGODB_URI`. Keep bootstrap/root credentials separate. Verify required index/transaction privileges without granting server administration to the application.
- [ ] Verify all indexes in `MongoConfig` actually exist, especially unique `(ownerId, slug)`, `(pipelineId, externalRunId)`, delivery IDs and active-incident guards.
- [ ] For pre-existing data, check duplicate/index conflicts before startup and migrate intentionally. Do not delete production data to get an index to build.
- [ ] Changing root credential env values does not change users already stored in `mongo_data`. Rotate inside Mongo and update consumers in a coordinated procedure.
- [ ] Test backup AND restoration of Mongo data plus access to the separately secured AES key. Without that key, stored webhook secrets cannot be recovered.
- [ ] Never run `docker compose down -v` on data you need. A single replica member is not high availability.
- [ ] Measure query plans and realistic data volume for search, analytics and large cascades. Source indexes do not prove every filter combination is efficient.

## 5. HTTPS, proxy and frontend/backend connectivity

- [ ] Provision a real TLS edge/certificate or a trusted local HTTPS tunnel. The shipped frontend nginx listens on HTTP port 80 internally; Compose alone does not provide HTTPS.
- [ ] For a local tunnel, forward your selected frontend host port (default `ngrok http 8081`), then set `PUBLIC_BASE_URL` and `CORS_ALLOWED_ORIGINS` to the actual HTTPS tunnel origin and recreate backend.
- [ ] Open the HTTPS frontend origin, not the raw HTTP listener. Secure refresh cookies must remain Secure/HttpOnly/SameSite=Strict.
- [ ] Keep browser `/api` and `/ws` on the same origin where possible. Verify proxying and WebSocket Upgrade headers end to end.
- [ ] Standalone Vite has **no API proxy configured** in `frontend/vite.config.ts`. `/api` will not magically reach Spring. Configure your trusted HTTPS development reverse proxy to route UI to Vite and `/api`, `/ws` to Spring, or deliberately configure supported HTTPS API/WS origins and their cookie/CORS/CSP implications.
- [ ] If using separate origins, review `frontend/nginx.conf` CSP `connect-src 'self'`, backend CORS and SameSite cookie behavior together. Do not simply allow every origin or weaken cookies.
- [ ] Configure the trusted edge's forwarding behavior. Current nginx overwrites `X-Forwarded-For` with its immediate peer and `X-Forwarded-Proto` with its own `$scheme`. Behind TLS termination this can mean a shared proxy IP and `http` reaching Spring.
- [ ] If real-client-IP/protocol propagation is needed, trust **only your actual edge addresses** using an explicit proxy trust design. Do not blindly forward attacker-supplied `X-Forwarded-For`/`X-Forwarded-Proto`. Test spoofed headers as well as legitimate traffic.
- [ ] Preserve the link between Compose frontend IP `172.30.0.10` and Tomcat trusted-proxy regex. If subnet conflicts require a change, change Compose subnet, frontend address and `application-docker.yml` regex together.
- [ ] Verify host ports remain loopback-only behind your edge/firewall. The backend and database should not become unintended public entry points.
- [ ] Confirm `/swagger-ui.html`, `/v3/api-docs`, `/api/health`, `/actuator/health`, nested SPA URLs and WSS work through the real edge. Test Swagger under the configured CSP; do not broadly relax headers if its UI requires a scoped policy adjustment.
- [ ] Verify TLS certificate trust/renewal, DNS and HSTS behavior. Ensure no proxy logs WebSocket ticket query strings or credentials.

## 6. Known source changes and release decisions

### 6.1 Fix failed/offline logout handling — observed issue

`frontend/src/hooks/useAuth.ts` clears local state in `finally`, even if the server logout request fails. `UserMenu`, `ProfilePage` and `SettingsPage` swallow the rejection with `.catch(() => undefined)`. Local credentials disappear, but a failed request does not prove the server refresh family/cookie was revoked; a later refresh can restore access.

- [ ] Change all three callers to report logout failure instead of silently presenting success.
- [ ] Define safe retry behavior for server revocation. Retain only what is needed in memory for retry, or provide an explicit authenticated session-revocation recovery flow; do not persist access tokens to implement this.
- [ ] Ensure failed revocation cannot silently auto-restore a session while the UI claims logout succeeded. Clear sensitive displayed/query data, but distinguish local lock/clear from confirmed server logout.
- [ ] Add tests for network failure, 5xx, subsequent reconnect/reload and successful cookie/family invalidation. Update the unconditional logout statement in README/security documentation to match actual guarantees.
- [ ] Re-run existing session-race tests after the change. An HttpOnly cookie cannot be deleted by ordinary frontend JavaScript.

### 6.2 Resolve dependency findings — not a blind version bump

- [ ] Run a fresh `npm audit --json` in `frontend/`; preserve a redacted report and review both production and toolchain dependencies.
- [ ] Review the recorded Vite/esbuild, Vitest/mocker and React Router advisories in `docs/frontend-validation.md`. Serving static nginx avoids running dev servers in production but does not erase dependency findings.
- [ ] Select supported patched versions from their current official release/security guidance. Requested Vite 5/Router 6 constraints may need an explicit ADR exception; do not invent a patched version or use `npm audit fix --force` without migration review.
- [ ] Coordinate `frontend/package.json`, regenerated `package-lock.json`, any affected Router/Vite/Vitest APIs/config/tests, Node engine constraints, frontend Docker base, CI Node version and README. Do not hand-edit lockfile integrity entries.
- [ ] Re-run `npm ci`, lint, typecheck, tests and build on the selected toolchain. The recorded successful run used Node 24 while delivered CI/Docker specify Node 20; that difference still needs validation and lifecycle review.
- [ ] Review Java, Spring Boot, Mongo, Maven, nginx and container-image support/advisories too. Pin tested image digests and GitHub Action commits for a reproducible production release if adopting that policy; keep an update process.

### 6.3 Conditional operational edits

- [ ] Set your real repository URL if the public GitHub link should be enabled; rebuild frontend.
- [ ] If changing internal backend port, update application env, backend Docker exposed/health port, nginx upstreams, Compose mapping and documentation together. Prefer leaving it 8080.
- [ ] If changing network addressing, update the three coupled trust/address settings described above.
- [ ] Decide and test static asset caching: consider explicit immutable hashed-asset caching, `index.html` revalidation, and missing-asset 404 handling instead of SPA HTML. This is release hardening, not an API credential requirement.
- [ ] Apply measured container CPU/memory and disk/log-retention limits appropriate to your host; test under those limits. No deployment-specific resource sizing is supplied.
- [ ] Treat compiler/runtime failures discovered by the gates as new concrete fixes with regression tests. No exact line replacement can honestly be provided before those failures exist.

## 7. Accounts, auth and admin bootstrap

- [ ] Before exposing public registration, create your intended first administrator in a private/restricted installation. First-ever registration becomes ADMIN; an unintended visitor must not win that bootstrap.
- [ ] Use a password of at least 10 characters and a strong unique value. Register a second USER account for ownership/role tests.
- [ ] Verify login sets the Secure refresh cookie at `/api/auth/refresh`, JWT stays in memory, reload silently refreshes, expired access refreshes once, and invalid/replayed refresh is rejected.
- [ ] Test parallel requests and multiple browser tabs. The client single-flight queue is per application instance; cross-tab refresh rotation/replay can require signing in again. If seamless multi-tab behavior is required, implement/test cross-tab coordination explicitly.
- [ ] Verify disabled accounts, changed roles and revoked sessions cannot retain protected API/socket access.
- [ ] Verify USER admin calls return 403 and another owner's project/pipeline/run/incident IDs return 404.
- [ ] Verify last-admin/self-demotion/self-disable protections and successful logout server revocation.
- [ ] Keep dev seed disabled in production. To use it, run an isolated database with the `dev` profile, `SEED_DEMO_DATA=true` and all four seed credentials. Docker profile deliberately disables it; root env edits alone cannot enable it.
- [ ] Retain seed credentials yourself: the delivered seed does not print passwords. Label demonstrations as seed data.

## 8. Real GitHub integration — external setup you must do

### Primary path: GitHub workflow_run webhook

- [ ] Choose a repository where you can manage Actions and webhooks; no GitHub PAT is required by this ingestion path.
- [ ] Copy `examples/flowsync-demo-ci.yml` to that repository's `.github/workflows/flowsync-demo-ci.yml`, commit and push. Ensure Actions are enabled and the workflow is available for dispatch on the appropriate branch.
- [ ] Create your FlowSync project and pipeline using real repository owner/name and exact workflow name/path supported by the resolver. The example display name is `FlowSync Demo CI`.
- [ ] Select the correct environment. Avoid ambiguous duplicate registrations for the same repository/workflow unless you have verified their routing behavior.
- [ ] Save the creation response's webhook secret and ingest token securely immediately. Later GET endpoints do not reveal them. If lost, rotate and update consumers.
- [ ] In GitHub repository Settings → Webhooks: set public HTTPS URL ending `/api/webhooks/github/actions`, content type `application/json`, the pipeline's one-time secret, active delivery, SSL verification enabled, and the Workflow runs event.
- [ ] Trigger the workflow and inspect GitHub delivery results and FlowSync delivery inspector. Verify real branch/SHA/actor/run link and state transitions.
- [ ] If the tunnel address changes, update root/backend public/CORS settings and GitHub webhook URL; recreate backend and reconnect the frontend.
- [ ] On pipeline secret rotation, update GitHub secret AND any fallback ingest token immediately: delivered rotation invalidates both old credential types.

### Fallback path: workflow posts compact ingest payload

- [ ] Prefer one reporting path per monitored workflow to avoid redundant/conflicting reports.
- [ ] In GitHub repository **Variables**, set `FLOWSYNC_INGEST_URL` to the public HTTPS URL ending `/api/webhooks/ingest`.
- [ ] In GitHub repository **Secrets**, set `FLOWSYNC_INGEST_TOKEN` to the one-time token for that pipeline. It is not `JWT_SECRET` or the webhook HMAC secret.
- [ ] Configure both or neither; the supplied workflow rejects half-configuration. They are GitHub settings, not additional backend env variables.
- [ ] Ensure the runner can reach the endpoint. GitHub-hosted runners cannot reach your laptop's localhost; a reachable tunnel/server is still needed.
- [ ] Verify actual successful and failed jobs report appropriate status. Never fabricate timestamps/results to populate the dashboard.
- [ ] Understand logs: FlowSync stores redacted event metadata, not downloaded full GitHub job console output. No missing PAT will turn this into console streaming; that would be a future implemented feature.

## 9. Build, CI and deployment gates

Execute separately from the stated directory; stop and fix failures. Do not commit private env files or upload unredacted logs.

| Directory | Command/check | Pass requirement |
|---|---|---|
| Any | `java -version`, `mvn -version`, `node --version`, `npm --version`, `docker compose version`, `docker info` | Correct intended toolchain; Maven uses JDK21; Docker accessible |
| `backend/` | `mvn -B verify` | Compile + unit and integration tests succeed with no disabled coverage gates |
| `frontend/` | `npm ci` | Lockfile-consistent installation |
| `frontend/` | `npm run lint` | No lint errors/warnings gate failure |
| `frontend/` | `npm run typecheck` | Strict TypeScript clean |
| `frontend/` | `npm run test -- --run` | All tests pass; inspect new regression tests too |
| `frontend/` | `npm run build` | Real production bundle succeeds |
| Repository root | `node scripts/check-consistency.mjs` | Source consistency passes; not a substitute for runtime contract tests |
| Repository root | `docker compose config --quiet` | Env interpolation/config valid without exposing secrets |
| Repository root | `docker compose build` | Both images build, including Java package/layer extraction |
| Repository root | `docker compose up -d --wait` | Mongo primary, backend and frontend healthy |
| Repository root | `FLOWSYNC_SMOKE_URL=https://your-actual-origin bash scripts/smoke-compose.sh` | Real liveness and unauthenticated 401; replace origin first |

- [ ] Inspect Maven Surefire/Failsafe reports and verify `*IT` integration suites actually ran; a skipped test is not a pass.
- [ ] Testcontainers/CI use test configuration; do not add production credentials to make tests pass.
- [ ] Push to your GitHub repository and observe all jobs in `.github/workflows/ci.yml` pass. Uploaded artifact generation and image builds do not deploy a service.
- [ ] Configure hosting, domain, TLS, backups and monitoring yourself. Container registry credentials and image publishing/deployment automation are only needed if you choose to add that workflow; none are secretly missing from the current build-only CI.
- [ ] Test restart with retained Mongo volume and backend restart with active clients; verify reconnect and persisted operational effects recovery.

## 10. Full real integration acceptance checklist

Check against persisted data, not only visible toasts. Use a disposable test project for destructive tests.

- [ ] Register/login/me; invalid credentials generic; malformed email/password validation; throttling returns 429/Retry-After.
- [ ] Missing/expired/tampered JWT; disabled account; refresh rotation/replay; failed and successful logout.
- [ ] Create/search/page/edit/delete projects; same owner slug collision suffix; separate owners do not collide; cascade counts match actual deletion.
- [ ] Create/edit/list/filter/delete pipelines; correct owner enforcement; credentials returned only once; rotation invalidates old credentials; inactive pipeline rejects ingestion.
- [ ] Signed GitHub delivery creates run/log/audit; tampered signature rejects and audits; unsupported event returns 202; malformed headers/body and unknown workflow use documented errors.
- [ ] Duplicate delivery produces no second run or operational effect; queued → in_progress → completed updates one run; rerun attempt and out-of-order delivery behavior is correct.
- [ ] Latest status, run detail, logs, filters by status/environment/project/pipeline/branch/date, sorting and pagination all agree with Mongo records.
- [ ] Payload/log redaction strips sender/installation and token/secret keys; no secret/password/JWT/signature appears in application/proxy logs or returned DTOs.
- [ ] Ticket issue → real WSS connect → authorized subscription → real webhook alert; ticket expires and cannot be reused; foreign subscription rejected.
- [ ] Heartbeat, disconnect, 10-failure reconnect stop/manual retry, logout cleanup, five-session and twenty-subscription bounds; proxy timeout does not kill healthy sockets.
- [ ] Dashboard patches/invalidation work without manual refresh; no duplicate alerts; disconnected data marked stale; reconnect refreshes.
- [ ] Health insufficient-data state; known sample score factors; failure streak; median duration regression and absolute threshold match fixtures/formulas.
- [ ] Three failures open incident; acknowledge/note/manual resolve work; success auto-resolves; illegal transition 409; recovery notification has actual failed count and timing.
- [ ] Long-running run generates one alert/notification, not one every scheduler tick; restart does not duplicate persisted effects.
- [ ] Notifications filter/page/read/read-all and unread badge agree; ownership enforced.
- [ ] Dashboard counters/trends/activity/environment rollups, comparison and search use actual accessible records; empty histories do not fabricate metrics.
- [ ] Delivery inspector metadata/detail, admin users/roles/status, audit filters and system health work; USER cannot access admin APIs.
- [ ] Every frontend route loads directly and after refresh; public links, forms, copy controls, confirmations and external run URLs work or are explicitly disabled.
- [ ] Actual browser keyboard navigation, focus restoration, screen-reader labels/live announcements, light/dark contrast, mobile layout and loading/error/empty states are reviewed manually.
- [ ] Test timezone/null timestamps, no `NaN`/invalid dates, safe URL navigation, 401/403/404/409/429/5xx messages and correlation IDs.

## 11. Production operations and limits

- [ ] Establish secret access control, independent secure backup and a tested rotation procedure. AES key rotation requires migration/re-encryption or coordinated pipeline credential replacement; do not just overwrite its env value.
- [ ] Keep a single backend instance unless you implement shared ticket/rate/session coordination. Current in-memory structures are not horizontally scalable.
- [ ] Measure shared-proxy rate limiting with real client addresses; do not raise every limit to hide a forwarding problem.
- [ ] Set disk capacity/alerts, database backups, restore drills, TLS renewal, dependency update cadence and incident ownership.
- [ ] Review index TTL changes, large transaction/cascade bounds, portfolio analytics cost and expected retention. Record measured limits.
- [ ] Record that delivery counters reset on restart, live sockets do not replay missed events, offline cache is memory-only, dashboard live coverage is capped at 19 projects, and immutable per-attempt history is not provided.
- [ ] Do not promise organizations/teams, other CI providers, email/Slack/mobile push, password-reset/MFA, console log streaming or multi-instance HA. These are feature additions, not hidden env values you forgot to enter.
- [ ] Capture documentation screenshots yourself only if desired; `docs/images/README.md` lists intended filenames. They are documentation assets, not a runtime blocker.
- [ ] Update `BUILD_STATE.md` and `docs/validation-report.md` with actual commands/results after your fixes. Do not change unexecuted warnings to green without evidence.

## 12. Completion sign-off

- [ ] Mandatory secrets/endpoints configured; no example values in deployment; no real secrets committed.
- [ ] Backend verify, frontend gates, image builds, Compose health and CI all pass.
- [ ] Failed logout issue fixed and tested; dependency findings resolved or explicitly assessed with a documented release decision.
- [ ] Actual GitHub webhook and browser WSS flow pass; ownership and admin denial verified against server.
- [ ] TLS/proxy trust, bootstrap, backup/restore and browser review complete.
- [ ] Remaining limitations accepted and documented; release owner/date/evidence recorded.

Release owner: __________  Tested commit: __________  Deployment origin: __________  Date: __________

## Appendix A — exact environment line inventory

Edit corresponding private files/process values as described above. These are all non-comment entries from the three delivered examples.

| Delivered template | Line | Variable |
|---|---:|---|
| `.env.example` | 3 | `COMPOSE_PROJECT_NAME` |
| `.env.example` | 4 | `SPRING_PROFILES_ACTIVE` |
| `.env.example` | 5 | `BACKEND_PORT` |
| `.env.example` | 6 | `FRONTEND_PORT` |
| `.env.example` | 7 | `MONGO_DATABASE` |
| `.env.example` | 8 | `MONGO_USERNAME` |
| `.env.example` | 9 | `MONGO_PASSWORD` |
| `.env.example` | 10 | `MONGO_REPLICA_SET` |
| `.env.example` | 11 | `MONGO_REPLICA_KEY` |
| `.env.example` | 12 | `MONGODB_URI` |
| `.env.example` | 13 | `JWT_SECRET` |
| `.env.example` | 14 | `JWT_EXPIRATION_MS` |
| `.env.example` | 15 | `REFRESH_TOKEN_EXPIRATION_MS` |
| `.env.example` | 16 | `WEBHOOK_ENCRYPTION_KEY` |
| `.env.example` | 17 | `GITHUB_WEBHOOK_SECRET` |
| `.env.example` | 18 | `PUBLIC_BASE_URL` |
| `.env.example` | 19 | `CORS_ALLOWED_ORIGINS` |
| `.env.example` | 20 | `SERVE_HTTPS` |
| `.env.example` | 21 | `SEED_DEMO_DATA` |
| `.env.example` | 22 | `SEED_ADMIN_EMAIL` |
| `.env.example` | 23 | `SEED_ADMIN_PASSWORD` |
| `.env.example` | 24 | `SEED_USER_EMAIL` |
| `.env.example` | 25 | `SEED_USER_PASSWORD` |
| `.env.example` | 26 | `WEBHOOK_AUDIT_RETENTION_DAYS` |
| `.env.example` | 27 | `LOG_LEVEL` |
| `.env.example` | 28 | `VITE_API_BASE_URL` |
| `.env.example` | 29 | `VITE_WS_URL` |
| `.env.example` | 30 | `VITE_REPOSITORY_URL` |
| `.env.example` | 32 | `FLOWSYNC_SMOKE_URL` |
| `backend/.env.example` | 3 | `SPRING_PROFILES_ACTIVE` |
| `backend/.env.example` | 4 | `SERVER_PORT` |
| `backend/.env.example` | 5 | `MONGODB_URI` |
| `backend/.env.example` | 6 | `JWT_SECRET` |
| `backend/.env.example` | 7 | `JWT_EXPIRATION_MS` |
| `backend/.env.example` | 8 | `REFRESH_TOKEN_EXPIRATION_MS` |
| `backend/.env.example` | 9 | `WEBHOOK_ENCRYPTION_KEY` |
| `backend/.env.example` | 11 | `GITHUB_WEBHOOK_SECRET` |
| `backend/.env.example` | 12 | `PUBLIC_BASE_URL` |
| `backend/.env.example` | 13 | `CORS_ALLOWED_ORIGINS` |
| `backend/.env.example` | 15 | `SERVE_HTTPS` |
| `backend/.env.example` | 16 | `SEED_DEMO_DATA` |
| `backend/.env.example` | 17 | `SEED_ADMIN_EMAIL` |
| `backend/.env.example` | 18 | `SEED_ADMIN_PASSWORD` |
| `backend/.env.example` | 19 | `SEED_USER_EMAIL` |
| `backend/.env.example` | 20 | `SEED_USER_PASSWORD` |
| `backend/.env.example` | 21 | `WEBHOOK_AUDIT_RETENTION_DAYS` |
| `backend/.env.example` | 22 | `LOG_LEVEL` |
| `frontend/.env.example` | 3 | `VITE_API_BASE_URL` |
| `frontend/.env.example` | 5 | `VITE_WS_URL` |
| `frontend/.env.example` | 7 | `VITE_REPOSITORY_URL` |

## Appendix B — exact source edit/review anchors

These anchors identify observed issues or coupled configuration, not a claim that every listed line must change in every deployment. Search by the shown text after line numbers shift.

| File | Line | Anchor | Action |
|---|---:|---|---|
| `frontend/src/hooks/useAuth.ts` | 11 | `} finally {` | Fix/report failed server logout and retry behavior. |
| `frontend/src/components/layout/UserMenu.tsx` | 43 | `.catch(() => undefined)` | Do not swallow logout failure. |
| `frontend/src/pages/app/ProfilePage.tsx` | 50 | `.catch(() => undefined)` | Do not swallow logout failure. |
| `frontend/src/pages/app/SettingsPage.tsx` | 116 | `.catch(() => undefined)` | Do not swallow logout failure. |
| `frontend/vite.config.ts` | 12 | `server: {host:'127.0.0.1',port:5173,strictPort:true,cors:false},` | Supply actual HTTPS development routing; no API proxy exists here. |
| `frontend/nginx.conf` | 6 | `listen 80;` | External TLS termination required. |
| `frontend/nginx.conf` | 20 | `add_header Content-Security-Policy "default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self'; connect-src 'self'; object-src 'none'; base-uri 'self'; frame-ancestors 'none'; form-action 'self'" always;` | Review only if actual deployment needs scoped additional origins/Swagger policy. |
| `frontend/nginx.conf` | 27 | `proxy_set_header X-Forwarded-For $remote_addr;` | Configure trusted edge/client-IP handling, never arbitrary header trust. |
| `frontend/nginx.conf` | 38 | `proxy_set_header X-Forwarded-For $remote_addr;` | Configure trusted edge/client-IP handling, never arbitrary header trust. |
| `frontend/nginx.conf` | 48 | `proxy_set_header X-Forwarded-For $remote_addr;` | Configure trusted edge/client-IP handling, never arbitrary header trust. |
| `frontend/nginx.conf` | 28 | `proxy_set_header X-Forwarded-Proto $scheme;` | Verify actual HTTPS propagation through trusted edge. |
| `frontend/nginx.conf` | 39 | `proxy_set_header X-Forwarded-Proto $scheme;` | Verify actual HTTPS propagation through trusted edge. |
| `frontend/nginx.conf` | 51 | `try_files $uri $uri/ /index.html;` | Optional explicit missing-asset/caching policy. |
| `docker-compose.yml` | 35 | `SPRING_PROFILES_ACTIVE: docker` | Compose forces docker profile. |
| `docker-compose.yml` | 62 | `ipv4_address: 172.30.0.10` | Change together with subnet and Tomcat trust if needed. |
| `docker-compose.yml` | 68 | `- subnet: 172.30.0.0/24` | Change together with frontend address and Tomcat trust if needed. |
| `backend/src/main/resources/application-docker.yml` | 19 | `internal-proxies: '172\.30\.0\.10'` | Must match trusted frontend IP. |
| `backend/src/main/resources/application-docker.yml` | 10 | `enabled: false` | Seed intentionally disabled in docker. |
| `frontend/package.json` | 52 | `"vite": "5.4.21",` | Dependency review/migration; regenerate lockfile. |
| `frontend/package.json` | 53 | `"vitest": "3.2.6"` | Dependency review/migration; regenerate lockfile. |
| `frontend/package.json` | 31 | `"react-router-dom": "6.30.6",` | Dependency review/migration; regenerate lockfile. |
| `frontend/Dockerfile` | 1 | `FROM node:20-alpine AS build` | Align selected supported Node with CI/local toolchain. |
| `.github/workflows/ci.yml` | 31 | `node-version: '20'` | Align with tested frontend Docker/local Node. |
| `backend/src/main/resources/application.yml` | 23 | `port: ${SERVER_PORT:8080}` | Only if changing backend internal listener; update health/upstream references too. |
| `backend/src/main/resources/application.yml` | 97 | `analytics:` | Threshold changes require deliberate tests/docs updates. |
| `README.md` | 108 | `Access JWTs live in memory for 15 minutes. Refresh credentials are hashed on the server and rotated through an HttpOnly/Secure/Strict cookie with a seven-day absolute family lifetime. Logout revokes the family and clears browser query state. The first-ever account becomes ADMIN; later accounts USER. Only server-side ownership/permission checks enforce authorization; inaccessible resources return 404, admin-role violations 403. See [security](docs/security.md).` | Qualify guarantees and document failed logout recovery after fix. |

## Appendix C — backend test inventory to execute

Run `mvn -B verify`; all of these supplied suites must be examined in the reports, not assumed passed.

- [ ] `backend/src/test/java/com/flowsync/integration/AdminSecurityIT.java`
- [ ] `backend/src/test/java/com/flowsync/integration/AggregatesIT.java`
- [ ] `backend/src/test/java/com/flowsync/integration/AuthIT.java`
- [ ] `backend/src/test/java/com/flowsync/integration/IncidentNotificationIT.java`
- [ ] `backend/src/test/java/com/flowsync/integration/OwnershipIT.java`
- [ ] `backend/src/test/java/com/flowsync/integration/ProjectPipelineIT.java`
- [ ] `backend/src/test/java/com/flowsync/integration/RunQueriesIT.java`
- [ ] `backend/src/test/java/com/flowsync/integration/SecurityControlsIT.java`
- [ ] `backend/src/test/java/com/flowsync/integration/WebSocketIT.java`
- [ ] `backend/src/test/java/com/flowsync/integration/WebhookIT.java`
- [ ] `backend/src/test/java/com/flowsync/unit/AnalyticsCalculatorTest.java`
- [ ] `backend/src/test/java/com/flowsync/unit/CryptoServiceTest.java`
- [ ] `backend/src/test/java/com/flowsync/unit/GitHubStatusMapperTest.java`
- [ ] `backend/src/test/java/com/flowsync/unit/JwtServiceTest.java`
- [ ] `backend/src/test/java/com/flowsync/unit/RedactorTest.java`
- [ ] `backend/src/test/java/com/flowsync/unit/RunTransitionPolicyTest.java`
- [ ] `backend/src/test/java/com/flowsync/unit/SignatureVerifierTest.java`
- [ ] `backend/src/test/java/com/flowsync/unit/SlugServiceTest.java`
- [ ] `backend/src/test/java/com/flowsync/unit/TicketServiceTest.java`

## Appendix D — final archive identity

- Archive: `FlowSync-Batch-05.zip`
- SHA-256: `3a71979ed11379e556b8fbd41446126e5d7831c0ad4d625ea368e332670a212a`
- This is a separate manual checklist; the archive has not been changed by this review.
