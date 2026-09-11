# Plain WebSocket protocol

Endpoint: /ws/alerts. No STOMP, SockJS or JWT URL parameter.

POST /api/ws/ticket with the access JWT returns a single-use 43-character ticket and expiresInSeconds=60. Tickets are 32 random bytes, bound to a user/family, stored in a bounded ConcurrentHashMap, swept periodically and atomically consumed. Handshake Origin and current account/family are checked.

Browsers cannot set Authorization on native WebSocket handshakes. A short-lived consumed ticket in the URL bounds credential reuse compared with a long-lived JWT, but a stolen unconsumed ticket can still race the legitimate client. Proxies must not log query strings.

```mermaid
sequenceDiagram
  participant C as React
  participant T as Ticket API
  participant W as Socket handler
  participant P as Persisted effects
  C->>T: POST ticket with bearer
  T-->>C: Single-use ticket, 60 seconds
  C->>W: Upgrade with ticket and Origin
  W->>W: Consume ticket and check session
  C->>W: SUBSCRIBE target and id
  W->>W: Authorize project ownership
  W-->>C: SUBSCRIPTION_ACK or ERROR
  P->>W: Committed alert payload
  W-->>C: ALERT data
  C->>C: Patch known records, invalidate queries
```

Commands are JSON: action SUBSCRIBE/UNSUBSCRIBE with target PROJECT/PIPELINE and id, or action PING. Legacy Doc subscribe shapes are also accepted. Responses use type SUBSCRIPTION_ACK, UNSUBSCRIPTION_ACK, ERROR, PONG or ALERT, plus sentAt. ALERT data preserves eventType/projectId/pipelineId/pipelineName/status/branch/commitSha/message/createdAt and adds runId/environment/durationSeconds/severity.

Events: PIPELINE_RUN_STARTED, PIPELINE_RUN_COMPLETED, PIPELINE_RUN_UPDATED, PIPELINE_RECOVERED, INCIDENT_CREATED, INCIDENT_RESOLVED and LONG_RUNNING_DETECTED. UPDATED supports queued/unknown changes without insignificant-event notifications.

Server bounds: five sessions per user, oldest closed on excess; twenty subscriptions; 90-second idle cutoff; 8-KiB command frames; serialized bounded outbound writes. Close/error paths remove reverse indexes. Logout, account change and deleted resources revoke relevant access.

One frontend provider owns the connection. Subscriptions are reference-counted and replayed. Retry delays are 1,2,4,8,16,30 seconds, then 30, with ±20% jitter. Ten consecutive failures stop retries and show Reconnect. A stable ten-second connection resets failures, avoiding endless rapid-flap loops. Each attempt fetches a new ticket; opening is bounded by a 15-second timeout. PING every 25 seconds detects missing frames. Stop/logout/unload cancels timers and ignores old socket callbacks.

Connection success reloads active queries. Alerts validate IDs/status/timestamp/severity before patching known records. Missing timestamps are not fabricated. A bounded event-key set limits duplicate toasts. Durable notifications and API history remain the recovery source; no guaranteed socket replay is claimed.

Dashboard covers 19 projects and discloses larger portfolios. Open a specific project/pipeline for focused monitoring. Frontend tests use a socket boundary double and fake timers; backend WebSocketIT defines real webhook-to-socket verification but has not run locally.

