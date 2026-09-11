# MongoDB model

MongoDB 7 replica-set transactions support multi-document ingestion, effects and cascades. Collections are exactly users, projects, pipelines, pipeline_runs, pipeline_run_logs, webhook_events, notifications, incidents, audit_logs. String IDs serialize ObjectId hex. BaseDocument supplies audited timestamps, version for optimistic concurrency and seed marker. Controllers serialize DTOs only.

| Collection | Important fields and role |
|---|---|
| users | name,email,passwordHash,role,enabled,lastLoginAt; embedded refresh families/hash history and bootstrap marker |
| projects | ownerId,name,description,slug,repositoryUrl,isActive |
| pipelines | projectId,name,provider,repositoryOwner,repositoryName,workflowName,environment,isActive,webhookSecretEncrypted,webhookSecretLast4,ingestTokenHash |
| pipeline_runs | pipelineId,projectId,externalRunId,status,rawStatus,rawConclusion,branch,commitSha,commitMessage,triggeredBy,runUrl,environment,startedAt,completedAt,durationSeconds,failureReason,attempt,longRunningNotified; internal ordering/effects state |
| pipeline_run_logs | pipelineRunId,projectId,pipelineId,logLevel,message,redacted rawPayload,status,createdAt |
| webhook_events | provider,eventType,verified deliveryId or unique audit-attempt identity,suppliedDeliveryId,repositoryFullName,pipelineId,signatureValid,processed,duplicate,failureReason,errorCode,processingDurationMs,httpStatus,receivedAt |
| notifications | userId,type,severity,title,message,resource IDs,read,readAt; effectKey and alert metadata support deduplicated effects/activity |
| incidents | pipelineId,projectId,environment,state,title,failureCount,first/latest failure IDs and times,resolution/acknowledgement actors and timestamps,notes |
| audit_logs | actorId,actorEmail,action,resourceType,resourceId,ipAddress,userAgent,correlationId,allowlisted metadata,outcome |

Project slug uniqueness is (ownerId,slug), not global. Pipeline run identity is (pipelineId,externalRunId), independent of delivery deduplication. Higher provider attempts update this document, so full immutable attempt history is not claimed. Webhook secret ciphertext replaces the Doc's incompatible hash design; see security.md and ADRs R1/R5/R10.

ProjectId and environment are denormalized onto each run to scope/filter without application-side joins. They reflect ingestion-time context; metadata edits do not rewrite old history. orderingAt permits stable queued-event ordering without inventing a provider start time. pending-effects fields let a scheduler retry committed ingestion effects. MongoDB references are logical, not database-enforced foreign keys; services and transactions enforce relationships.

```mermaid
erDiagram
  USERS ||--o{ PROJECTS : owns
  PROJECTS ||--o{ PIPELINES : contains
  PIPELINES ||--o{ PIPELINE_RUNS : executes
  PIPELINE_RUNS ||--o{ PIPELINE_RUN_LOGS : records
  PIPELINES ||--o{ INCIDENTS : raises
  USERS ||--o{ NOTIFICATIONS : receives
  PIPELINES ||--o{ WEBHOOK_EVENTS : audits
  USERS ||--o{ AUDIT_LOGS : acts
```

## Declared indexes

Generated from MongoConfig. Startup creates indexes and refuses a standalone server. The partial active-incident index permits at most one OPEN/ACKNOWLEDGED incident per pipeline. Notification effect uniqueness prevents replayed post-processing duplicates. The bootstrap partial index arbitrates the first administrator. Rejected/duplicate audit attempts have unique attempt IDs so they do not poison verified delivery deduplication.

| Collection | Name | Fields | Type |
|---|---|---|---|
| users | ux_users_email | email ASC | unique |
| users | ux_users_bootstrap | bootstrapAdmin ASC | unique partial |
| users | ix_users_refresh_hash | refreshSessions.tokenHash ASC | standard |
| users | ix_users_refresh_used_hash | refreshSessions.usedTokenHashes ASC | standard |
| projects | ux_projects_owner_slug | ownerId ASC, slug ASC | unique |
| projects | ix_projects_owner | ownerId ASC | standard |
| pipelines | ix_pipelines_project | projectId ASC | standard |
| pipelines | ix_pipelines_workflow | repositoryOwner ASC, repositoryName ASC, workflowName ASC | standard |
| pipeline_runs | ux_runs_identity | pipelineId ASC, externalRunId ASC | unique |
| pipeline_runs | ix_runs_pipeline_time | pipelineId ASC, startedAt DESC, _id DESC | standard |
| pipeline_runs | ix_runs_project_status_time | projectId ASC, status ASC, startedAt DESC | standard |
| pipeline_runs | ix_runs_environment_time | environment ASC, startedAt DESC | standard |
| pipeline_runs | ix_runs_pending_effects | effectsPending ASC, updatedAt ASC | standard |
| pipeline_runs | ix_runs_long_running | status ASC, longRunningNotified ASC, startedAt ASC | standard |
| pipeline_run_logs | ix_logs_run_time | pipelineRunId ASC, createdAt ASC, _id ASC | standard |
| webhook_events | ux_webhook_delivery | deliveryId ASC | unique |
| webhook_events | ttl_webhook_events | createdAt ASC | standard TTL configurable days |
| webhook_events | ix_webhook_pipeline_time | pipelineId ASC, receivedAt DESC | standard |
| notifications | ix_notifications_user_read_time | userId ASC, read ASC, createdAt DESC | standard |
| notifications | ux_notifications_effect | userId ASC, effectKey ASC | unique partial |
| incidents | ix_incidents_pipeline_state | pipelineId ASC, state ASC | standard |
| incidents | ux_incidents_active | pipelineId ASC | unique partial |
| audit_logs | ix_audit_actor_time | actorId ASC, createdAt DESC | standard |
| users | ix_users_created | createdAt ASC, _id DESC | standard |
| users | ix_users_role_enabled | role ASC, enabled ASC | standard |
| projects | ix_projects_owner_updated | ownerId ASC, updatedAt DESC, _id DESC | standard |
| projects | ix_projects_updated | updatedAt ASC, _id DESC | standard |
| pipelines | ix_pipelines_project_updated | projectId ASC, updatedAt DESC, _id DESC | standard |
| pipelines | ix_pipelines_project_environment | projectId ASC, environment ASC | standard |
| pipeline_runs | ix_runs_pipeline_order | pipelineId ASC, orderingAt DESC, createdAt DESC, _id DESC | standard |
| pipeline_runs | ix_runs_project_order | projectId ASC, orderingAt DESC, createdAt DESC, _id DESC | standard |
| pipeline_runs | ix_runs_project_time | projectId ASC, startedAt DESC, _id DESC | standard |
| pipeline_runs | ix_runs_pipeline_status_time | pipelineId ASC, status ASC, startedAt DESC, _id DESC | standard |
| pipeline_runs | ix_runs_pipeline_pending_order | pipelineId ASC, effectsPending ASC, orderingAt ASC | standard |
| pipeline_run_logs | ix_logs_project_time | projectId ASC, createdAt DESC | standard |
| incidents | ix_incidents_project_state_updated | projectId ASC, state ASC, updatedAt DESC | standard |
| incidents | ix_incidents_project_updated | projectId ASC, updatedAt DESC, _id DESC | standard |
| notifications | ix_notifications_user_time | userId ASC, createdAt DESC, _id DESC | standard |
| notifications | ix_notifications_project_type_time | projectId ASC, type ASC, createdAt DESC | standard |
| notifications | ix_notifications_pipeline | pipelineId ASC | standard |
| webhook_events | ix_webhook_received | receivedAt ASC, _id DESC | standard |
| audit_logs | ix_audit_resource_time | resourceType ASC, resourceId ASC, createdAt DESC | standard |
| audit_logs | ix_audit_created | createdAt ASC, _id DESC | standard |

TTL cleanup is eventual, not an exact deadline. Changing retention requires verifying the existing index options/migrating the TTL index deliberately; startup may reject conflicting existing options. Back up before schema/index migrations.

Scope/time indexes support bounded queries, but optional filter/sort combinations may still sort or scan within the authorized scope. No claim is made that every combination is covered or that execution plans were benchmarked. Literal substring search is not an index-only search engine.

Project deletion transaction removes child pipelines, runs, logs, incidents and notifications; pipeline deletion removes its corresponding descendants. Redacted webhook/audit records remain for ADMIN inspection until retention. Very large cascades can exceed transaction limits and fail atomically; chunked administrative purge is future work.
