# API integration reference

All application routes use JSON over HTTPS. Authenticated calls carry Authorization: Bearer with the memory access JWT. Every resource ID is a Mongo ObjectId string. ADMIN may access all projects; notification ownership stays personal even for ADMIN.

## Response contracts

Success has success=true, message, data, timestamp. Errors have success=false, message, errorCode, timestamp, path, correlationId; validation adds fieldErrors entries with field/message. Paged data has content, page, size, totalElements, totalPages, hasNext. Page is zero-based and size is capped at 100. Dates are UTC ISO-8601; optional measurements are null, never zero-filled. Public /api/health deliberately returns a minimal direct status/version/timestamp object.

401 means missing/expired credentials; the frontend retries protected requests once through single-flight refresh. 403 means insufficient role/permission. Missing and inaccessible resources both return 404. 400/422 validation, 409 conflicts, 429 rate limits and 5xx availability failures are mapped centrally; supported controllers currently use 400 for Bean Validation. 429 includes Retry-After. Do not expose raw server exceptions. Correlation IDs support investigation without credentials.

Pipeline creation returns id,name,webhookUrl,webhookSecret,ingestToken,pipeline. Rotation returns pipelineId,webhookSecret,ingestToken,webhookSecretLast4. Save plaintext once; subsequent GETs never return it. Run detail uses runId, not id. Latest-status has pipelineId,pipelineName,status,branch,commitSha,startedAt,completedAt,durationSeconds,runId,hasRun. With no run, hasRun=false, status=UNKNOWN and nullable measurements.

## Endpoint inventory

Generated from delivered controller mappings; request/response type names point to backend DTOs, mirrored under frontend/src/types. Common errors: 400,401,403,404,409,429,500,503 as applicable. Webhooks add 202 unsupported and 200 duplicate. Creation uses 201. OpenAPI annotations on the source enumerate declared outcomes; use /swagger-ui.html and /v3/api-docs on the running installation for schemas.

| Method | Endpoint | Authentication | Request/filter input | Response type | Consumer |
|---|---|---|---|---|---|
| GET | /api/admin/users | ADMIN | query: page, size | ApiResponse&lt;PagedResponse&lt;com.flowsync.auth.AuthDtos.UserProfile&gt;&gt; | admin |
| PATCH | /api/admin/users/{id}/role | ADMIN | AdminDtos.ChangeRole | ApiResponse&lt;com.flowsync.auth.AuthDtos.UserProfile&gt; | admin |
| PATCH | /api/admin/users/{id}/status | ADMIN | AdminDtos.ChangeStatus | ApiResponse&lt;com.flowsync.auth.AuthDtos.UserProfile&gt; | admin |
| GET | /api/admin/system-health | ADMIN | None | ApiResponse&lt;AdminDtos.SystemHealth&gt; | admin |
| GET | /api/audit-logs | ADMIN | query: actorId, action, resourceType, from, to, page, size | ApiResponse&lt;PagedResponse&lt;AuditDtos.View&gt;&gt; | audit |
| POST | /api/auth/register | Public | AuthDtos.RegisterRequest | ResponseEntity&lt;ApiResponse&lt;AuthDtos.AuthResponse&gt;&gt; | auth |
| POST | /api/auth/login | Public | AuthDtos.LoginRequest | ResponseEntity&lt;ApiResponse&lt;AuthDtos.AuthResponse&gt;&gt; | auth |
| POST | /api/auth/refresh | Refresh cookie + Origin | None | ResponseEntity&lt;ApiResponse&lt;AuthDtos.AuthResponse&gt;&gt; | auth |
| GET | /api/auth/me | JWT + resource scope | None | ResponseEntity&lt;ApiResponse&lt;AuthDtos.UserProfile&gt;&gt; | auth |
| POST | /api/auth/logout | JWT + resource scope | None | ResponseEntity&lt;ApiResponse&lt;Void&gt;&gt; | auth |
| GET | /api/health | Public | None | HealthResponse | common |
| GET | /api/dashboard/summary | JWT + resource scope | None | ApiResponse&lt;DashboardDtos.Summary&gt; | dashboard |
| GET | /api/dashboard/failure-trend | JWT + resource scope | query: days | ApiResponse&lt;java.util.List&lt;DashboardDtos.FailureBucket&gt;&gt; | dashboard |
| GET | /api/dashboard/activity | JWT + resource scope | query: limit | ApiResponse&lt;java.util.List&lt;DashboardDtos.Activity&gt;&gt; | dashboard |
| GET | /api/environments | JWT + resource scope | None | ApiResponse&lt;java.util.List&lt;DashboardDtos.EnvironmentSummary&gt;&gt; | dashboard |
| GET | /api/incidents | JWT + resource scope | query: state, pipelineId, environment, page, size | ApiResponse&lt;PagedResponse&lt;IncidentDtos.View&gt;&gt; | incident |
| GET | /api/incidents/{id} | JWT + resource scope | None | ApiResponse&lt;IncidentDtos.View&gt; | incident |
| POST | /api/incidents/{id}/acknowledge | JWT + resource scope | None | ApiResponse&lt;IncidentDtos.View&gt; | incident |
| POST | /api/incidents/{id}/resolve | JWT + resource scope | None | ApiResponse&lt;IncidentDtos.View&gt; | incident |
| POST | /api/incidents/{id}/notes | JWT + resource scope | IncidentDtos.AddNote | ApiResponse&lt;IncidentDtos.View&gt; | incident |
| GET | /api/notifications | JWT + resource scope | query: page, size, read, type, severity | ApiResponse&lt;PagedResponse&lt;NotificationDtos.View&gt;&gt; | notification |
| GET | /api/notifications/unread-count | JWT + resource scope | None | ApiResponse&lt;NotificationDtos.Count&gt; | notification |
| PATCH | /api/notifications/{id}/read | JWT + resource scope | None | ApiResponse&lt;NotificationDtos.View&gt; | notification |
| POST | /api/notifications/read-all | JWT + resource scope | None | ApiResponse&lt;Void&gt; | notification |
| POST | /api/projects/{projectId}/pipelines | JWT + resource scope | PipelineDtos.Write | ResponseEntity&lt;ApiResponse&lt;PipelineDtos.Created&gt;&gt; | pipeline |
| GET | /api/pipelines | JWT + resource scope | query: page, size, search, environment, status | ApiResponse&lt;PagedResponse&lt;PipelineDtos.View&gt;&gt; | pipeline |
| GET | /api/projects/{projectId}/pipelines | JWT + resource scope | query: page, size, search, environment, status | ApiResponse&lt;PagedResponse&lt;PipelineDtos.View&gt;&gt; | pipeline |
| GET | /api/pipelines/{pipelineId} | JWT + resource scope | None | ApiResponse&lt;PipelineDtos.View&gt; | pipeline |
| PUT | /api/pipelines/{pipelineId} | JWT + resource scope | PipelineDtos.Write | ApiResponse&lt;PipelineDtos.View&gt; | pipeline |
| DELETE | /api/pipelines/{pipelineId} | JWT + resource scope | None | ApiResponse&lt;Void&gt; | pipeline |
| POST | /api/pipelines/{pipelineId}/rotate-secret | JWT + resource scope | None | ResponseEntity&lt;ApiResponse&lt;PipelineDtos.Rotated&gt;&gt; | pipeline |
| POST | /api/projects | JWT + resource scope | ProjectDtos.Write | ApiResponse&lt;ProjectDtos.View&gt; | project |
| GET | /api/projects | JWT + resource scope | query: page, size, search | ApiResponse&lt;PagedResponse&lt;ProjectDtos.View&gt;&gt; | project |
| GET | /api/projects/{projectId} | JWT + resource scope | None | ApiResponse&lt;ProjectDtos.View&gt; | project |
| GET | /api/projects/{projectId}/summary | JWT + resource scope | None | ApiResponse&lt;com.flowsync.dashboard.DashboardDtos.ProjectSummary&gt; | project |
| PUT | /api/projects/{projectId} | JWT + resource scope | ProjectDtos.Write | ApiResponse&lt;ProjectDtos.View&gt; | project |
| DELETE | /api/projects/{projectId} | JWT + resource scope | None | ApiResponse&lt;Void&gt; | project |
| GET | /api/pipelines/{pipelineId}/analytics | JWT + resource scope | None | ApiResponse&lt;AnalyticsDtos.Analytics&gt; | run |
| GET | /api/pipelines/compare | JWT + resource scope | query: ids | ApiResponse&lt;java.util.List&lt;AnalyticsDtos.Comparison&gt;&gt; | run |
| GET | /api/runs | JWT + resource scope | query: projectId, pipelineId, status, environment, branch, from, to, page, size, sort | ApiResponse&lt;PagedResponse&lt;RunDtos.View&gt;&gt; | run |
| GET | /api/projects/{pathProjectId}/runs | JWT + resource scope | query: projectId, pipelineId, status, environment, branch, from, to, page, size, sort | ApiResponse&lt;PagedResponse&lt;RunDtos.View&gt;&gt; | run |
| GET | /api/pipelines/{pathPipelineId}/runs | JWT + resource scope | query: projectId, pipelineId, status, environment, branch, from, to, page, size, sort | ApiResponse&lt;PagedResponse&lt;RunDtos.View&gt;&gt; | run |
| GET | /api/pipelines/{pipelineId}/runs/{runId} | JWT + resource scope | None | ApiResponse&lt;RunDtos.View&gt; | run |
| GET | /api/pipelines/{pipelineId}/latest-status | JWT + resource scope | None | ApiResponse&lt;RunDtos.LatestStatus&gt; | run |
| GET | /api/runs/{runId}/logs | JWT + resource scope | query: page, size | ApiResponse&lt;PagedResponse&lt;RunDtos.Log&gt;&gt; | run |
| GET | /api/search | JWT + resource scope | query: q | ApiResponse&lt;SearchDtos.Results&gt; | search |
| POST | /api/webhooks/ingest | Ingest token | byte | ApiResponse&lt;WebhookDtos.Result&gt; | webhook |
| POST | /api/webhooks/github/actions | HMAC | byte | ResponseEntity&lt;ApiResponse&lt;WebhookDtos.Result&gt;&gt; | webhook |
| GET | /api/webhooks/deliveries | JWT + resource scope | query: page, size, pipelineId | ApiResponse&lt;PagedResponse&lt;WebhookDtos.Delivery&gt;&gt; | webhook |
| GET | /api/webhooks/deliveries/{id} | JWT + resource scope | None | ApiResponse&lt;WebhookDtos.Delivery&gt; | webhook |
| POST | /api/ws/ticket | JWT + resource scope | None | ResponseEntity&lt;ApiResponse&lt;TicketService.Issued&gt;&gt; | websocket |

Actuator /actuator/health is public with details restricted to authorized ADMIN; /actuator/info is ADMIN-only. Other actuator endpoints are not exposed. WebSocket GET /ws/alerts is ticket-authenticated and is registered outside REST controllers.

## Query semantics

Run history supports status, environment, projectId, pipelineId, branch, from (inclusive), to (exclusive), page,size,sort. Sort fields: startedAt,createdAt,durationSeconds with asc/desc. Nested paths enforce path/resource membership. Pipeline list supports search, environment and latest status. Projects support paginated literal search. Notification filters are read,type,severity; incidents use state,pipelineId,environment. Search q is capped at 100 and safely escaped. Compare accepts one to four comma-separated ids. Dashboard trend days is 1–90, activity limit 1–100.

Environment values DEVELOPMENT/STAGING/PRODUCTION are used in JSON. Legacy dev/prod query aliases are accepted. Status UNKNOWN remains a real state; unmapped GitHub states are not counted as successful runs.

## Frontend-to-backend map

api/auth.ts → AuthController and TicketController; projects.ts → ProjectController; pipelines.ts → PipelineController/AnalyticsController; runs.ts → RunController; dashboard.ts → DashboardController; incidents.ts → IncidentController; notifications.ts → NotificationController; operations.ts → SearchController, WebhookInspectorController, AuditController and AdminController. All typed calls use axiosClient.request and the same envelope.

No additional mobile APIs or fake dashboard endpoints were invented. Additional dashboard/search/admin/incident routes are the explicit EXTENDED contract. Compact ingestion adds required deliveryId for replay protection. Pipeline rotation rotates both credential types. API-client methods cover global and nested pipeline lists; global runs with IDs supply the UI's equivalent scoped history queries.
