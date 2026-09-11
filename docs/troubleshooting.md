# Troubleshooting

| Symptom | Likely cause | Fix |
|---|---|---|
| Startup rejects JWT/encryption key | Missing, placeholder or wrong decoded length | Generate independent base64 32-byte values and inject environment |
| Mongo startup never healthy | Replica key, credentials, replica initialization or old volume credentials | Inspect container status privately; verify matching credentials and key; preserve data |
| Transactions unavailable | Standalone MongoDB | Configure a replica set and wait for primary |
| First install role unexpected | Existing account or simultaneous registration | Inspect users as an authorized admin; bootstrap is first-ever account only |
| Login works, reload loses session | HTTP/cross-site setup or refresh Origin mismatch | Use same-site trusted HTTPS and exact allowed origin |
| Refresh suddenly rejected | Replayed token, old tab, disabled user or expired family | Sign in again; avoid simultaneous stale refresh across tabs |
| WebSocket handshake rejected | Used/expired ticket, missing Origin or inactive session | Obtain a fresh ticket per attempt; validate origin and account |
| Live connection offline | Network failure or ten consecutive failed attempts | Check API/tunnel availability, then Reconnect |
| Connected but project not updating | Subscription denied or outside dashboard's 19-project scope | Open the project/pipeline and inspect error notification |
| GitHub returns 401 | Wrong secret or body altered after signing | Copy current secret to GitHub; preserve raw bytes; rotate if lost |
| Webhook returns 404 | Repository/workflow mismatch | Register exact owner/repository/workflow path or name |
| Webhook 409 | Inactive pipeline or ambiguous registration | Enable intended registration and resolve workflow/secret ambiguity |
| Duplicate returns 200 but no run added | Correct replay protection | Send a new delivery ID for a new event, not a retry identity |
| No duration/health | Required timestamps/samples missing | Wait for actual complete provider history; no values are fabricated |
| No GitHub console log text | Only event metadata is ingested | Use Open on GitHub for console output |
| Search or auth 429 | Rate bucket exhausted or shared proxy peer | Honor Retry-After; configure only a trusted edge IP chain |
| Production page refuses to start | HTTP or invalid VITE URL | Use HTTPS/WSS or correct build-time environment and rebuild |
| npm ci lock error | package.json and lock altered independently | Regenerate intentionally with npm install, then commit both |
| Maven rejects toolchain | Java 17 or Maven older than 3.9 | Install/use JDK 21 and Maven 3.9 |
| Testcontainers fails | Docker unavailable or image fetch denied | Start Docker and permit required official images |
| CSS/JS stale after upgrade | Proxy cache or old dist | Rebuild container, avoid caching index.html and retry |
| Unknown API error | Server/storage failure | Use the displayed correlation ID; inspect sanitized server logs |
| HMAC breaks after key change | Old encrypted secrets use old AES key | Restore key or perform controlled migration/credential rotation |

Do not paste JWTs, cookies, signatures or one-time secrets into bug reports. Include the safe correlation ID, endpoint, status, expected behavior and a redacted reproduction.

