# GitHub Actions integration

## Primary: native workflow_run webhook

1. Start FlowSync at a publicly reachable HTTPS origin.
2. Register the repository owner/name and exact workflow name or .github/workflows/file.yml.
3. Save the one-time webhook secret in your secret manager.
4. In the monitored GitHub repository, Settings → Webhooks → Add webhook: use the pipeline's webhook URL, application/json, that secret, and workflow runs events.
5. Copy examples/flowsync-demo-ci.yml into the monitored repository's .github/workflows directory. Trigger it with workflow_dispatch or push.
6. Inspect GitHub's delivery status and FlowSync's Webhook deliveries. Open pipeline run history/live monitoring.

GitHub sends X-GitHub-Event, X-Hub-Signature-256 and X-GitHub-Delivery. Only workflow_run is processed; unsupported events are audited and receive 202. Exact path wins over name when matching registrations; ambiguous matches are rejected rather than guessing. Repositories with multiple pipelines must configure the correct per-pipeline webhook secret.

```mermaid
flowchart TD
  RAW["Raw bytes and required headers"] --> H{"Headers valid?"}
  H -->|No| E400["400 malformed"]
  H -->|Yes| EV{"workflow_run?"}
  EV -->|No| E202["202 audited unsupported event"]
  EV -->|Yes| LOOK["Parse and resolve pipeline"]
  LOOK -->|No match| E404["404 audited"]
  LOOK --> SIG{"HMAC valid?"}
  SIG -->|No| E401["401 audited"]
  SIG -->|Yes| D{"Verified delivery already exists?"}
  D -->|Yes| DUP["200 duplicate, no state change"]
  D -->|No| SAVE["Transactional run/log/delivery write"]
  SAVE --> EFFECT["Incident, recovery, notification effects"]
  EFFECT --> WS["Broadcast after commit"]
```

Pipeline inactive returns 409. Malformed JSON returns 400. Signature comparison uses raw bytes and constant-time digest comparison. Changing whitespace after signing invalidates a request. Logs contain redacted metadata, not full GitHub console output.

## Fallback: compact workflow report

POST /api/webhooks/ingest with X-FlowSync-Token. The example's optional last step sends this report only when both repository variable FLOWSYNC_INGEST_URL and secret FLOWSYNC_INGEST_TOKEN are configured. Set the URL to the HTTPS origin plus /api/webhooks/ingest. Use the one-time ingest token, not the webhook HMAC secret.

Required JSON fields: deliveryId, repositoryOwner, repositoryName, workflowName, externalRunId, status. Optional metadata: branch, commitSha, commitMessage, triggeredBy, runUrl (HTTPS), startedAt, completedAt, updatedAt, attempt, failureReason. The sample records actual runner timestamps and actual GitHub context values; no fake history is created. deliveryId includes run ID, attempt and reporting step. Internal statuses or job.status aliases are accepted.

Choose one path per monitored workflow where practical. Both share run identity and transition logic, but simultaneous reports with different timestamps may be ignored as already terminal. The fallback supports private/local runners that can reach FlowSync without GitHub's webhook infrastructure reaching it; it still requires network reachability from the runner. A GitHub-hosted runner cannot reach your private laptop localhost address.

## Local tunnel with ngrok

Run the frontend proxy on loopback port 8081, then run ngrok http 8081. Take the HTTPS URL shown by ngrok; set PUBLIC_BASE_URL and CORS_ALLOWED_ORIGINS to that exact origin and recreate the backend. Open the app through that HTTPS URL, not the internal HTTP port. Register the webhook using the same origin. Reconfigure GitHub and the backend if the tunnel URL changes. Do not disable TLS validation or expose the development server.

Configure ngrok's own account outside the repository. Its access logs/inspector may capture requests, so avoid retaining credential-bearing bodies or WebSocket tickets and review retention. No tunnel authentication token is committed.

## Demonstrating failures

Dispatch the sample with fail=true three times, allowing each to complete. Open the incident, acknowledge and add a note. Dispatch with fail=false: the incident resolves automatically and a recovery event is persisted. Workflow queue time makes this demonstration longer than five minutes on some runners. A failed/cancelled runner can prevent fallback reporting; the primary webhook is preferred for reliable provider lifecycle events.

