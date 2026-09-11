# Frontend delivery validation

Batch 4 implements the React 18 / TypeScript SPA against the delivered Spring Boot DTOs and routes. No production API mocks are installed. The public preview is explicitly labelled illustrative data.

## Executed checks

- npm install completed; exact direct versions and a generated package-lock.json are included.
- npm run typecheck passed with strict TypeScript.
- npm run lint passed with zero warnings.
- npm run build passed, including lazy page chunks. No source maps are emitted.
- npm run test -- --run: 12 suites, 29 tests passed, none skipped.
- Ten principal Java DTO/TypeScript interface field sets were mechanically compared and matched.
- All 146 originally planned frontend paths exist. Added ResourcePicker, resource-form tests, session-race tests and this validation record.

Tests cover auth validation and destination restoration, protected/admin navigation, four dashboard states, all seven status badges, run URL/API filters, notification read counts, incident acknowledgement, command palette keyboard navigation, WebSocket backoff/replay, session single-flight/logout races, and credential-safe project/pipeline creation.

## Boundaries

Browser preview access returned ERR_BLOCKED_BY_CLIENT; no browser visual, responsive or accessibility certification is claimed. The preview was stopped. Subsequent user instructions prohibit further visual preview attempts. React DOM tests passed, but actual Spring Boot/MongoDB/browser end-to-end execution is still unverified. Backend Java 21/Maven/Docker gates remain as documented in the prior checkpoint.

npm audit reports 1 high and 5 moderate findings, no critical findings after compatible Axios/Router/Vitest updates. Remaining findings involve Vite 5/esbuild tooling, Vitest's browser mock path and React Router 6. The requested major-version constraints are retained. Do not expose development/test servers publicly. Production serves static dist output, does not run Vite/Vitest, does not use SSR hydration, and validates dynamic navigation with safeNext. These reduce relevant exposure but are not a claim that every advisory is remediated.

Relevant advisories: https://github.com/advisories/GHSA-4w7w-66w2-5vf9 ; https://github.com/advisories/GHSA-82fw-gwwq-j7x9 ; https://github.com/advisories/GHSA-wrjc-x8rr-h8h6 ; https://github.com/advisories/GHSA-337j-9hxr-rhxg . Re-evaluate the pinned stack before public deployment.

## Integration decisions

Access tokens remain in memory. Query data is cleared on account changes/logout. Refresh is single-flight with generation checks against late restoration. API errors retain safe correlation IDs. One-time credentials use short-lived component state, never query storage. Offline data is memory-only and explicitly stale after synchronization failure. Reconnect refreshes active queries. Dashboard subscriptions cover up to 19 projects, reserving one of the server's 20 slots for focused navigation; larger portfolios get an explicit coverage notice. Repeated socket events are deduplicated in a bounded set.

Production requires same-site HTTPS/WSS and Secure refresh cookies. VITE_API_BASE_URL may be relative (/api); empty VITE_WS_URL derives the current origin. Development must configure the actual backend address or a trusted same-origin proxy. The full deployment guide is the next delivery.
