# Security

## Trust boundaries

Client role checks improve navigation only. Spring Security and ResourceAccessGuard enforce server permissions and ownership. An inaccessible project/pipeline/run/incident returns the same 404 as a missing resource. ADMIN endpoints additionally require method-level ADMIN authorization.

Passwords use BCrypt strength 12, at least 10 characters, and at most 72 UTF-8 bytes. Account records never leave controllers directly. Public DTOs exclude password hashes, encrypted webhook secrets and ingest hashes.

## Session lifecycle

Access JWTs use HS256, a configured >=32-byte key, 15-minute lifetime, issuer, subject, email, role, iat, exp, jti and session-family sid. Authentication reloads enabled/role/session state from MongoDB rather than trusting a stale role claim alone.

Opaque refresh tokens are generated randomly, stored only as hashes within users, and delivered in a Secure/HttpOnly/SameSite=Strict cookie scoped to /api/auth/refresh. Rotation uses version-checked persistence. Used-token replay revokes the family. Families have an absolute seven-day limit, five concurrent families and bounded rotation history. A lost rotation response or simultaneous cross-tab replay can require sign-in again; no plaintext recovery cache is kept.

```mermaid
sequenceDiagram
  participant U as Browser
  participant A as Auth API
  participant M as MongoDB
  U->>A: Register or login
  A->>M: Verify password and create refresh family
  A-->>U: Memory JWT and Secure refresh cookie
  U->>A: Protected request with JWT
  A->>M: Check active user and family
  A-->>U: Authorized DTO
  U->>A: Refresh cookie with allowed Origin
  A->>M: Atomically rotate token hash
  A-->>U: New JWT and rotated cookie
  U->>A: Logout bearer request
  A->>M: Revoke family
  A-->>U: Clear cookie
```

Access tokens are never in localStorage/sessionStorage. Query cache is memory-only and cleared on account changes/logout. This reduces persistent XSS token theft, but active XSS can still act as the user. CSP, escaped React rendering and avoiding raw HTML injection are complementary controls, not an XSS-proof claim.

Refresh requires an allowed Origin, rejects cross-site fetch context and uses Strict cookies. Other mutations authenticate with a bearer header, not the cookie. These reduce CSRF exposure; changing the cookie policy or adding cookie-authenticated APIs requires a new CSRF review.

## Webhook credentials

R1 replaces the nonfunctional BCrypt-HMAC design with AES-256-GCM using a base64 32-byte WEBHOOK_ENCRYPTION_KEY. A fresh 12-byte IV and authentication tag accompany each encryption. The database contains base64(iv):base64(ciphertext+tag), a display last-four suffix, and a separate SHA-256 ingest-token hash. Creation/rotation disclose replacements once with no-store. Rotation invalidates both old credentials. Losing the encryption key makes stored secrets unrecoverable; restore the correct key or rotate all affected pipeline credentials.

HMAC is computed over exact raw request bytes and compared with MessageDigest.isEqual. Rejected delivery IDs do not reserve verified deduplication identities. Rejected and duplicate attempts still receive redacted audit rows.

## Transport and headers

Use same-site HTTPS/WSS at a trusted TLS edge. SERVE_HTTPS controls HSTS only. Never disable certificate checks. Explicit CORS origins allow credentials; wildcards are rejected. nginx supplies nosniff, DENY, no-referrer, HSTS and CSP. Emotion currently needs inline styles; a future nonce-based policy can tighten style-src. Access logs are off, and WebSocket proxy error logging suppresses ticket-bearing request lines.

Docker trusts forwarded addresses only from the fixed frontend address 172.30.0.10; nginx overwrites X-Forwarded-For with its observed peer. An upstream tunnel/proxy may still aggregate users into one rate bucket. Configure its documented trusted real-IP chain before relying on per-person limits. Never trust arbitrary client-supplied forwarded headers.

## Abuse and logging

IP buckets: auth 5/min, webhook 120/min, search 30/min and global authenticated API 300/min; 429 includes Retry-After. Buckets, tickets and sessions are bounded. Request bodies are capped at 1 MiB, incoming socket commands at 8 KiB, pagination at 100, search at 100 literal-regex characters. No trust-all TLS code exists.

Correlation IDs are sanitized and reflected in errors. Passwords, tokens, signatures, secret-bearing payloads and raw exception messages that may contain values are not logged. Redactor recursively removes sensitive keys, sender and installation. Audit metadata has an allowlist. Seed credentials are environment-only, never printed.

## Threat model and limits

| Threat | Control | Residual risk |
|---|---|---|
| IDOR | Central ownership guard and scoped queries | Requires integration tests to remain enforced on every new route |
| Stolen access token | Short TTL, family revocation, DB enabled checks | Usable until invalidated/expired |
| Replay/tampering | HMAC, token hash, unique verified delivery ID and run identity | Compromised signing credentials still authorize forged events |
| Stored-secret theft | AES-GCM separate environment key | Process/env compromise exposes decryption capability |
| Abuse | Bounded in-memory limits | Shared IPs and horizontal deployment need deployment-specific controls |
| Dependency attacks | Exact pins, lockfile, audit review | Six frontend advisory findings remain; see frontend-validation.md |
| Data loss | Mongo transactions and named volume | Single replica member is not high availability; backup/restore testing required |

Do not publicly deploy this checkpoint as security-certified. Backend execution, dependency remediation and environment-specific review remain operator gates.

