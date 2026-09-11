# Build and deployment

## Prerequisites

JDK 21, Maven 3.9, Node 20, npm, Docker Engine/Desktop with Compose v2, and a trusted HTTPS edge or development tunnel. Node 20/Vite 5/React Router 6 are retained as requested; review lifecycle/advisory limits before public deployment.

## Docker setup

1. Copy root .env.example to .env.
2. Generate independent JWT and webhook keys using openssl rand -base64 32. Generate Mongo password using openssl rand -hex 24 and replica key using openssl rand -base64 48. Put values only into .env or a secret manager. Set a non-placeholder Mongo username.
3. Set MONGODB_URI with the same Mongo credentials, mongodb host, flowsync_db database, authSource=admin and replicaSet=rs0. Hex passwords avoid URI encoding mistakes.
4. Set PUBLIC_BASE_URL and CORS_ALLOWED_ORIGINS to the actual HTTPS frontend origin. Keep VITE_API_BASE_URL=/api and VITE_WS_URL empty for same-origin deployment.
5. Run docker compose config --quiet, then docker compose up --build -d --wait.
6. Terminate trusted HTTPS in front of 127.0.0.1:8081. The application intentionally refuses production HTTP configuration. Internal container health checks use HTTP; no passwords/JWTs are sent in those checks.
7. Set FLOWSYNC_SMOKE_URL to the HTTPS origin and run bash scripts/smoke-compose.sh.

The Mongo entrypoint writes an environment-supplied authentication key with mode 400. The health check initializes a single-member replica set if uninitialized, then waits for primary. Mongo must be a replica set for transactions. The named volume persists state. Existing volumes retain their original root credentials; changing .env does not rotate a database account automatically.

```mermaid
flowchart TD
  Browser["Browser / GitHub"] --> TLS["Trusted HTTPS edge or tunnel"]
  TLS --> N["nginx frontend, loopback 8081"]
  N -->|REST / WS| B["Spring Boot, port 8080"]
  B --> M["MongoDB 7 replica set"]
  M --> V["mongo_data volume"]
```

The backend port is loopback-bound for administration. Mongo has no host port. Docker network 172.30.0.0/24 reserves frontend 172.30.0.10; changing either requires updating the exact trusted proxy setting. nginx overwrites forwarded IPs; arbitrary inbound headers cannot choose the backend rate-limit identity. A tunnel can aggregate clients under its peer IP. Configure a trusted real-IP chain explicitly if required.

## Local source development

Start a MongoDB 7 replica set with a primary accessible to your host. Inject backend/.env.example values through the shell or IDE; Spring does not load dotenv files itself. Run mvn -B verify, then mvn spring-boot:run from backend. Do not use production data for tests.

In frontend: npm ci; configure .env.local from frontend/.env.example with the real API/WS addresses, then npm run dev. Use a trusted HTTPS development proxy when testing refresh cookies. The Vite server binds loopback and is not a production server. For the simplest authenticated end-to-end setup use the Compose/ngrok same-origin path.

## Build and release

Backend: mvn -B verify produces target/flowsync-backend.jar. Frontend: npm run lint, npm run typecheck, npm run test -- --run, npm run build produces dist. Docker multi-stage builds contain only the backend runtime/layers and nginx static output. Build-image jobs do not substitute for integration tests.

Before public release: resolve relevant dependency advisories, execute backend/Testcontainers/Compose gates, scan/pin image digests, test backup restore, set resource limits, use a dedicated Mongo application account with appropriate database/index privileges, and review TLS/proxy settings. Compose initially uses configured Mongo administrative credentials for straightforward bootstrap; this is not a least-privilege production credential claim.

## Data operations

Back up MongoDB consistently together with separately stored WEBHOOK_ENCRYPTION_KEY. Test recovery in an isolated environment. Do not delete mongo_data to troubleshoot an existing installation. docker compose down stops services and retains data; adding -v deletes the volume and must be an intentional operator decision.

Credential rotation: rotate pipeline credentials through the UI and update GitHub/runner secrets immediately. JWT key changes invalidate access tokens; refresh behavior still follows persisted families. Encryption-key rotation requires a controlled decrypt/re-encrypt migration or rotating every pipeline; changing the key alone breaks existing signatures.

CI uses GitHub-hosted Linux, Testcontainers, Maven/npm caches, test/build gates and artifact upload. It builds images without pushing or deploying. No repository secrets are required by the tests; keys are generated inside test setup.

