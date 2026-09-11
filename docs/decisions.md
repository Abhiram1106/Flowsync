# FlowSync architecture decisions

Status: accepted design; implementation proceeds by the batch manifest. A decision in
this ledger is not evidence that a later-batch feature has already been implemented.

## Explicit overrides

| ADR | Decision | Consequence |
|---|---|---|
| ADR-001 / R1 | Encrypt each webhook secret with AES-256-GCM; store last four characters and a separate SHA-256 ingest-token hash. | Plaintext is returned once at creation/rotation; never in read DTOs or logs. |
| ADR-002 / R2 | Implement HMAC GitHub ingress and token-authenticated compact ingress. | Both call one normalized ingestion service. |
| ADR-003 / R3 | Require JDK 21 and Maven 3.9. | Maven Enforcer rejects other major Java versions. |
| ADR-004 / R4 | Use only the nine specified application collections. | Embedded refresh sessions and pending effects avoid extra collections. |
| ADR-005 / R5 | Make project slug uniqueness owner-scoped. | A compound unique index enforces `(ownerId, slug)`. |
| ADR-006 / R6 | Retain UNKNOWN in the status model. | Unmapped states are visible and safely logged. |
| ADR-007 / R7 | Deliver the React website after core backend work. | No Android code is reused. |
| ADR-008 / R8 | Use single-use, 60-second WebSocket tickets. | Long-lived JWTs never appear in socket URLs. |
| ADR-009 / R9 | Compose has frontend, backend and MongoDB services. | nginx provides same-origin API and WebSocket proxying. |
| ADR-010 / R10 | Run identity is `(pipelineId, externalRunId)`. | State changes and newer attempts update one run document. |

## Engineering decisions

| ADR | Decision | Consequence |
|---|---|---|
| ADR-011 | Keep bounded, hashed refresh-session entries inside users. | Rotation is atomic and plaintext refresh tokens are never persisted. |
| ADR-012 | Reserve first-admin bootstrap using a unique partial user index. | Concurrent initial registrations cannot create two bootstrap admins. |
| ADR-013 | Require a transaction-capable replica set or mongos. | Startup rejects standalone MongoDB; a single-node replica set is not HA. |
| ADR-014 | Record pending effects inside runs and use deterministic notification effect keys. | Interrupted post-processing is recoverable without a broker/outbox collection. |
| ADR-015 | Separate unverified audit-attempt identity from an authentic supplied delivery ID. | An attacker cannot poison verified delivery deduplication. |
| ADR-016 | Reject stale state changes; permit valid higher attempts. | Delivery arrival order cannot regress the authoritative run. |
| ADR-017 | Resolve webhook candidates by path/name and verified credentials. | Unresolved ambiguity is rejected rather than choosing an arbitrary pipeline. |
| ADR-018 | Normalize the Doc's environment aliases and legacy subscription messages. | Existing clients retain compatibility with canonical internal values. |
| ADR-019 | DELETE cascades; disabling uses PUT with inactive state. | Retained history is not accidentally described as deleted, or vice versa. |
| ADR-020 | Represent absent run measurements explicitly. | No synthetic run, zero duration or health score is created. |
| ADR-021 | SUCCESS/FAILED define analytics completion windows unless explicitly stated otherwise. | CANCELLED/SKIPPED do not inflate success or failure figures. |
| ADR-022 | Keep refresh cookies Secure in development and production. | Browser auth requires HTTPS; SERVE_HTTPS controls HSTS, not TLS provisioning. |
| ADR-023 | Seed credentials come from environment variables and are not logged. | The no-secret-logging requirement wins over the conflicting request to print passwords. |
| ADR-024 | Direct ingest requires runner-to-server network reachability. | Option B is not a tunnel and does not expose localhost to GitHub-hosted runners. |
| ADR-025 | Disable the public GitHub control when no repository URL is configured. | No fabricated repository or dead link is shipped. |
| ADR-026 | Deliver complete shared model dependencies before their service batches. | Each completed batch avoids imports of files that do not exist yet. |
| ADR-027 | Use the published Boot 3.5.16 patch instead of the design's tentative 3.5.14 baseline. | Stay within the required 3.x line while taking the later patch. |
| ADR-028 | Bootstrap security is deny-by-default; no generated demo user or permissive chain. | Batch 1 exposes only liveness and documentation, not business endpoints. |
| ADR-029 | Add dependencies when their first real consumer arrives. | JJWT, WebSocket, Bucket4j and test libraries are added in their feature batches. |
| ADR-030 | Inject environment variables explicitly; do not implement an implicit dotenv loader. | `.env.example` documents configuration; Compose/IDE/shell supplies actual values. |
| ADR-031 | Keep `/api/health` as the explicitly specified minimal liveness shape. | It returns status/version/time directly; normal application endpoints use envelopes. |
| ADR-032 | Reserve GITHUB_WEBHOOK_SECRET only as documented migration context. | The global value is not used to bypass required per-pipeline credentials. |
| ADR-033 | Persist theme only; tokens and business records do not enter localStorage. | Fresh page loads will restore authentication through the secure refresh flow. |
| ADR-034 | Use explicit named indexes and fail on conflicting definitions. | Retention/index changes need reviewed database maintenance, not silent index deletion. |
| ADR-035 | Configuration objects have no generated toString; secret validation reports names only. | Invalid key material is not echoed by custom validation errors. |
| ADR-036 | Pin springdoc 2.8.15 with Boot 3.5.16 and validate the resolved build when tools are available. | A compatibility matrix is not a substitute for compiling or testing this combination. |
| ADR-037 | Bind each access JWT to an embedded refresh family using an additional `sid` claim. | Logout, replay detection and session eviction invalidate subsequent HTTP access without waiting 15 minutes. Database role/enabled state overrides stale JWT claims. |
| ADR-038 | Keep a family's absolute seven-day expiry and bounded consumed-token hash history. | Rotation is a version-checked atomic user update. At 1024 rotations, require sign-in rather than discard replay evidence. A raced reuse revokes that family; clients must single-flight refresh. |
| ADR-039 | Require an allowlisted Origin on refresh, retain Secure/HttpOnly/SameSite=Strict, and reject cross-site Fetch Metadata. | CSRF is bounded beyond SameSite alone; curl/API clients must explicitly send the configured Origin. Same-site HTTPS hosting is required for browser sessions. |
| ADR-040 | Bound BCrypt inputs to 72 UTF-8 bytes and normalize email case on the server. | Passwords are not silently truncated; nonexistent-user login still performs BCrypt work and disabled-account login uses the same generic rejection. |
| ADR-041 | Sanitize exception messages while preserving stack frames, and allowlist audit metadata. | Credential-shaped inputs and Mongo duplicate-key messages never enter application error logs. Audit storage remains privileged data, not public telemetry. |
| ADR-042 | Initialize Mongo indexes during bean initialization, before the HTTP server starts. | Bootstrap-admin and email uniqueness are present before registration can accept traffic. Index failure prevents startup. |
| ADR-043 | Deliver every ZIP as a cumulative checkpoint, retaining earlier ZIPs. | Batch 2 includes all Batch 1 paths plus 25 new files; required integration changes are explicitly listed in BUILD_STATE.md. |
| ADR-044 | Use an authentication projection that excludes password and token hashes. | Ordinary authenticated requests load role, enabled state and family expiry only; refresh and login load credential material only on their dedicated paths. |

## Batch 2 authentication contract and operational notes

| Method/path | Request/authentication | Success data |
|---|---|---|
| POST `/api/auth/register` | JSON name/email/password, no role field | 201 accessToken/tokenType/expiresInSeconds/user; refresh cookie |
| POST `/api/auth/login` | JSON email/password | 200 accessToken/tokenType/expiresInSeconds/user; refresh cookie |
| POST `/api/auth/refresh` | Refresh cookie and configured Origin; no bearer required | 200 fresh access token/profile; rotated refresh cookie |
| GET `/api/auth/me` | Bearer access JWT | Current safe user profile |
| POST `/api/auth/logout` | Bearer access JWT | Success envelope with null data; family revoked, cookie cleared |

All responses use the standard API envelope and `Cache-Control: no-store`.
Unexpected role/owner/session fields in request JSON are rejected by the global
Jackson unknown-property policy. Safe profiles expose id/name/email/role/enabled,
lastLoginAt, createdAt and updatedAt. Credential DTOs suppress their `toString`.

JWTs use pinned JJWT 0.12.6, HS256, issuer `flowsync`, and the required sub/email/role/
iat/exp/jti claims plus `sid`. Verification requires a signed token, expected issuer,
HS256, valid subject/session identifiers, issued/expiry timestamps and valid role.
The database account and active family are checked on every protected request;
role in an old token cannot preserve privileges after a database role change.
This incurs one indexed account lookup per request and deliberately fails closed
when MongoDB is unavailable. Authorization is stateless with respect to servlet
sessions, but is not independent of database-backed session revocation.

Refresh values contain 32 SecureRandom bytes encoded as 43 Base64URL characters.
Only SHA-256 hashes are stored. Default limits are five concurrent families per
user and 1024 rotations per family. Both active and consumed hashes have indexes.
Expiry is absolute from login, not extended by rotation. Atomic compare-and-set
uses the user's optimistic version; concurrent losing rotations re-read the
record and identify a reused token. Reuse revokes only that family. The oldest
family is evicted on session-capacity overflow. Consumed hashes remain until the
family expires/is revoked/is evicted, or a subsequent login prunes expired entries.
There is no unbounded session collection. Losing a rotation response requires
sign-in again: the server does not retain plaintext tokens for replayable responses.

The cookie name is `__Secure-flowsync-refresh`, with no Domain attribute, path
`/api/auth/refresh`, HttpOnly, Secure and SameSite=Strict. Its name also appears in
OpenAPI. Logout identifies the family from the verified JWT's `sid`, so it does not
depend on a cookie being sent outside that narrow path. Refresh-origin rejection
does not clear cookies, preventing an untrusted origin from forcing a logout.
CORS failures use the error envelope; browsers still intentionally hide denied
cross-origin response bodies from JavaScript.

CSRF middleware is disabled because state-changing resource APIs require an
Authorization bearer value that browsers do not automatically attach. Refresh
rotates authentication state, so it additionally requires the Strict cookie,
allowlisted Origin and non-cross-site Fetch Metadata. Login/register accept JSON
only, with the same explicit CORS allowlist. This reduces CSRF exposure; it does
not protect against scripts already executing within a trusted origin.

Use a trusted HTTPS frontend/proxy with API paths on the same site. Setting
SERVE_HTTPS=false disables HSTS but never weakens cookies. A plain HTTP backend
directly opened in a browser is not the supported refresh/session setup. The
later nginx deployment provides the same-origin proxy; certificates/TLS termination
must still be configured as documented in the deployment batch.

First-admin reservation is enforced by the unique partial bootstrapAdmin index.
The bootstrap flag is internal and must survive later role changes. Provision the
first account while initial network access is restricted, before opening public
registration. A database storage failure after account insertion may leave an
account created even though its login response failed; retry login instead of
assuming registration rolled back. Auth/session writes are atomic per user,
while the following audit append is a separate write. Audit failure returns a
storage error rather than fabricating an audit record or successful confirmation.

The ownership guard includes complete shared project, pipeline, run and incident
models now, with their feature controllers arriving in the scheduled batches.
Missing and unauthorized resources use the same resource-specific 404. Permission
mapping is centralized in Role/Permission; the frontend is never the authority.
ADMIN restrictions already protect the reserved admin/audit paths; their actual
controllers and method annotations arrive in Batch 8.

AES-256-GCM uses a fresh 12-byte IV, a 128-bit authentication tag and the configured
32-byte key; the stored format is base64(iv):base64(ciphertext+tag). The crypto
service is implemented now. Pipeline secret creation/rotation endpoints arrive in
Batch 3. Session-revocation events provide the integration seam for Batch 6 socket
closure; no WebSocket implementation is claimed at this checkpoint.

The JWT builder/parser method names were checked against the published
[JJWT 0.12.6 API documentation](https://javadoc.io/static/io.jsonwebtoken/jjwt-api/0.12.6/io/jsonwebtoken/JwtParserBuilder.html).
That documentation check is not execution of the authentication flow.

## Support and verification boundaries

### Combined Batch 3 decisions

| ADR | Decision | Consequence |
|---|---|---|
| ADR-045 | Combine original batches 3–9 into delivery 3; 10–15 into delivery 4; 16–18 into delivery 5. | Preserve the original feature scope and manifest, using the smaller phases as internal checkpoints. No optional new features are added. |
| ADR-046 | Keep delivery deduplication inside the same transaction as run/log writes. | A failed transaction does not claim a delivery. Rejected and duplicate attempts use separate random audit identities plus suppliedDeliveryId. |
| ADR-047 | Require a globally unique deliveryId in compact direct-ingest bodies. | This is a documented extension to the Doc's fallback sample. It makes replay protection real; the final example workflow must supply it. |
| ADR-048 | Use an internal orderingAt field, distinct from measured startedAt. | Queued runs without provider start times can be latest without fabricating a start timestamp or duration. |
| ADR-049 | Denormalize projectId/pipelineId onto run logs. | The real activity feed can query owned log records by index without loading every run ID. No new collection is added. |
| ADR-050 | Run post-processing in its own transaction, including under executor saturation. | REQUIRES_NEW prevents CallerRunsPolicy from accidentally joining an already committed webhook transaction. Notifications are persisted before broadcasts. |
| ADR-051 | Serialize pending effects using the same versioned pipeline document as ingestion and deletion. | Workers process the oldest pending run first, reducing incident-ordering races. Failed work remains pending for the recovery scheduler. |
| ADR-052 | Fetch separate bounded analytics windows and merge by run ID. | Numerous non-completed runs cannot displace eligible health/duration samples from a blanket 200-row query. |
| ADR-053 | Keep status updates for queued/unknown events as PIPELINE_RUN_UPDATED. | Clients can invalidate live state without generating an insignificant-event notification. This extends the typed socket event vocabulary. |
| ADR-054 | Rotate both webhook and compact-ingest credentials together. | The one-time rotation response returns both replacements; the previous secret/token immediately stop working. |
| ADR-055 | Preserve webhook/audit records when deleting a project or pipeline. | Destructive operations remove runs, logs, incidents and notifications. ADMIN retains redacted historical audit evidence; users lose access after resource deletion. |
| ADR-056 | Treat generated seed values as explicit development records, never production fallback data. | Seed documents have seed=true and visible [Seed] names. Seed credentials are environment-provided and never logged. |
| ADR-057 | Use all terminal statuses to bound failure streaks, but SUCCESS/FAILED for health windows. | CANCELLED and SKIPPED break consecutive failures rather than counting as success. See analytics.md. |
| ADR-058 | Keep WebSocket delivery best effort after persisted effects commit. | Clients reconnect with a fresh ticket and reload server state. The platform does not claim durable socket message delivery. |
| ADR-059 | Report parser checks separately from compilation and integration tests. | The local Java 17 compiler module can parse these sources, but Java 21, Maven dependencies and Docker/Mongo test execution remain unavailable. |

The combined backend delivery supplies project/pipeline CRUD, both ingress paths,
run queries, ticket-authenticated plain WebSockets, deterministic analytics,
incidents/notifications, dashboard/environment/search endpoints, admin/audit APIs,
rate limiting and development seeding. The tests cover those implemented modules.
Frontend, Docker/CI and full operational documentation remain in deliveries 4/5.

Bucket4j is pinned to its published 8.10.1 core API, which provides the used greedy
refill builder and nonblocking consumption probe.
[Bucket4j 8.10.1 reference](https://bucket4j.com/8.10.1/toc.html).

### Operational limits to carry into delivery 5

- In-memory tickets, rate buckets and WebSocket sessions are single-instance
  structures. Ingestion counters are process-local and reset on restart.
- Rate limits currently use the servlet's remote address and ignore arbitrary
  forwarding headers. A trusted nginx proxy must be configured with an explicit
  trusted-proxy boundary in the deployment integration; otherwise clients behind
  that proxy share a rate bucket. Do not trust client-supplied X-Forwarded-For.
- Listing views and cross-pipeline health use indexed but per-pipeline queries.
  This is correct for the intended deployment; large portfolios need measured
  query optimization. No throughput or horizontal-scaling benchmark is claimed.
- Regex searches are escaped, length-bounded literal substring matches. Ownership
  and sort indexes support the surrounding query, but substring matching itself
  is not advertised as an index-only text-search engine.
- Cascade deletion is transactional. Very large projects may exceed MongoDB's
  transaction time budget and return an error rather than partially deleting data.
- Notifications are persisted in-app; no email, Slack or mobile push delivery is
  claimed. Log APIs expose redacted webhook metadata, not GitHub console streaming.
- Analytics use the current persisted run document, not separate immutable attempt
  snapshots. A rerun updates that run identity. Current incident state follows the
  accepted history; this is not a historical incident reconstruction engine.

Run `mvn -B verify` with Java 21, Maven 3.9 and a Docker daemon. Integration tests
start a real MongoDB 7 replica set through Testcontainers. Tests do not silently
skip when Docker is absent. Test-only rate limits are raised for fixture setup;
an explicit limiter test checks the real default five-request burst and 429 reply.

Spring's release notice identifies 3.5.16 as the final open-source 3.5 release.
The requested 3.x constraint is retained. Production deployment needs an explicit
support/security-maintenance decision; this source is not a support guarantee.
[Spring Boot 3.5.16 release notice](https://spring.io/blog/2026/06/25/spring-boot-3-5-16-available-now/).

The springdoc matrix lists 2.8.x for Boot 3.5.x.
[springdoc compatibility matrix](https://springdoc.org/v2/#_what_is_the_compatibility_matrix_of_springdoc_openapi_with_spring_boot).

Docker logging uses Spring Boot's built-in StructuredLogEncoder rather than adding
an unused JSON-logging library.
[Spring Boot logging reference](https://docs.spring.io/spring-boot/3.5/reference/features/logging.html).

Only the validations recorded in BUILD_STATE.md have been executed. No acceptance
gate is marked passed merely because the corresponding files exist.

## Frontend delivery decisions

| ADR | Decision | Rationale |
|---|---|---|
| ADR-060 | Retain React 18, MUI 5, Router 6 and Vite 5 with exact dependency pins. | Respect the specified architecture; remaining advisory findings are explicit in frontend-validation.md. |
| ADR-061 | Use browser memory for sessions and query cache; device storage for preferences only. | Avoid persistent access tokens and cross-account data leakage. |
| ADR-062 | Return one-time credentials directly into a dismissible component state. | Never place secrets in TanStack Query, URLs or localStorage. |
| ADR-063 | Replay ref-counted subscriptions and refresh server queries on reconnection. | Socket updates are best effort; persisted records remain authoritative. |
| ADR-064 | Reserve one live subscription and bound dashboard monitoring to 19 projects. | Respect the documented 20-subscription session ceiling; disclose coverage in the UI. |
| ADR-065 | Keep source ZIP delivery; no hosted deployment. | User explicitly requests cumulative project archives. |
| ADR-066 | Add ResourcePicker, two focused test files and frontend-validation.md to the manifest. | Named resource filters and session/credential boundary tests improve real usability and verification. |
| ADR-067 | Cache only in memory and display stale records after failed synchronization. | Useful temporary offline behavior without persisting sensitive pipeline metadata on shared devices. |
| ADR-068 | Report blocked browser QA separately from passing React DOM tests. | No visual verification was completed; the user then prohibited further previews. |

## Final packaging decisions

| ADR | Decision | Rationale |
|---|---|---|
| ADR-069 | Continue immediately from Batch 4 to Batch 5 without visual work. | Explicit latest user instruction supersedes the per-batch pause and preview work. |
| ADR-070 | Use a single-member authenticated Mongo replica set in Compose. | Transactions are mandatory; standalone Mongo cannot satisfy ingestion/cascade semantics. This is not high availability. |
| ADR-071 | Bind host ports to loopback and require an external trusted HTTPS edge/tunnel. | Avoid fake local certificates, plaintext production credentials and hardcoded keys. |
| ADR-072 | Trust forwarded IPs only from the fixed nginx container, which overwrites them. | Prevent clients choosing rate-limit identities. Upstream peer aggregation remains documented. |
| ADR-073 | Keep Docker/bootstrap credentials configurable; recommend a dedicated Mongo app account for production. | A minimal three-service bootstrap does not imply least-privilege production database credentials. |
| ADR-074 | Preserve runtime acceptance as unverified where tools are absent. | User will handle residual debugging; source existence and syntax checks do not prove a working backend or container deployment. |
