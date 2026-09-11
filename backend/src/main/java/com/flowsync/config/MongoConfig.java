package com.flowsync.config;

import com.mongodb.ReadConcern;
import com.mongodb.TransactionOptions;
import com.mongodb.WriteConcern;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import org.bson.Document;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.PartialIndexFilter;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration(proxyBeanMethods = false)
@EnableMongoAuditing(dateTimeProviderRef = "mongoDateTimeProvider")
@EnableTransactionManagement
public class MongoConfig {
    @Bean
    public DateTimeProvider mongoDateTimeProvider(Clock clock) {
        return () -> Optional.of(clock.instant());
    }

    @Bean
    public MongoTransactionManager transactionManager(MongoDatabaseFactory factory) {
        TransactionOptions options = TransactionOptions.builder()
                .readConcern(ReadConcern.SNAPSHOT).writeConcern(WriteConcern.MAJORITY).build();
        return new MongoTransactionManager(factory, options);
    }

    @Bean
    public InitializingBean mongoIndexes(MongoTemplate mongo, FlowSyncProperties properties) {
        return () -> {
            Document hello = mongo.executeCommand(new Document("hello", 1));
            if (!hello.containsKey("setName") && !"isdbgrid".equals(hello.getString("msg"))) {
                throw new IllegalStateException("FlowSync requires a MongoDB replica set or mongos for transactions");
            }
            add(mongo, "users", index("ux_users_email", "email").unique());
            add(mongo, "users", index("ux_users_bootstrap", "bootstrapAdmin").unique()
                    .partial(PartialIndexFilter.of(new Document("bootstrapAdmin", true))));
            add(mongo, "users", index("ix_users_refresh_hash", "refreshSessions.tokenHash"));
            add(mongo, "users", index("ix_users_refresh_used_hash", "refreshSessions.usedTokenHashes"));
            add(mongo, "projects", index("ux_projects_owner_slug", "ownerId")
                    .on("slug", Direction.ASC).unique());
            add(mongo, "projects", index("ix_projects_owner", "ownerId"));
            add(mongo, "pipelines", index("ix_pipelines_project", "projectId"));
            add(mongo, "pipelines", index("ix_pipelines_workflow", "repositoryOwner")
                    .on("repositoryName", Direction.ASC).on("workflowName", Direction.ASC));
            add(mongo, "pipeline_runs", index("ux_runs_identity", "pipelineId")
                    .on("externalRunId", Direction.ASC).unique());
            add(mongo, "pipeline_runs", index("ix_runs_pipeline_time", "pipelineId")
                    .on("startedAt", Direction.DESC).on("_id", Direction.DESC));
            add(mongo, "pipeline_runs", index("ix_runs_project_status_time", "projectId")
                    .on("status", Direction.ASC).on("startedAt", Direction.DESC));
            add(mongo, "pipeline_runs", index("ix_runs_environment_time", "environment")
                    .on("startedAt", Direction.DESC));
            add(mongo, "pipeline_runs", index("ix_runs_pending_effects", "effectsPending")
                    .on("updatedAt", Direction.ASC));
            add(mongo, "pipeline_runs", index("ix_runs_long_running", "status")
                    .on("longRunningNotified", Direction.ASC).on("startedAt", Direction.ASC));
            add(mongo, "pipeline_run_logs", index("ix_logs_run_time", "pipelineRunId")
                    .on("createdAt", Direction.ASC).on("_id", Direction.ASC));
            add(mongo, "webhook_events", index("ux_webhook_delivery", "deliveryId").unique());
            add(mongo, "webhook_events", index("ttl_webhook_events", "createdAt")
                    .expire(Duration.ofDays(properties.getWebhook().getAuditRetentionDays())));
            add(mongo, "webhook_events", index("ix_webhook_pipeline_time", "pipelineId")
                    .on("receivedAt", Direction.DESC));
            add(mongo, "notifications", index("ix_notifications_user_read_time", "userId")
                    .on("read", Direction.ASC).on("createdAt", Direction.DESC));
            add(mongo, "notifications", index("ux_notifications_effect", "userId")
                    .on("effectKey", Direction.ASC).unique()
                    .partial(PartialIndexFilter.of(new Document("effectKey", new Document("$type", "string")))));
            add(mongo, "incidents", index("ix_incidents_pipeline_state", "pipelineId")
                    .on("state", Direction.ASC));
            add(mongo, "incidents", index("ux_incidents_active", "pipelineId").unique()
                    .partial(PartialIndexFilter.of(new Document("state",
                            new Document("$in", java.util.List.of("OPEN", "ACKNOWLEDGED"))))));
            add(mongo, "audit_logs", index("ix_audit_actor_time", "actorId")
                    .on("createdAt", Direction.DESC));
            add(mongo,"users",index("ix_users_created","createdAt").on("_id",Direction.DESC));
            add(mongo,"users",index("ix_users_role_enabled","role").on("enabled",Direction.ASC));
            add(mongo,"projects",index("ix_projects_owner_updated","ownerId").on("updatedAt",Direction.DESC).on("_id",Direction.DESC));
            add(mongo,"projects",index("ix_projects_updated","updatedAt").on("_id",Direction.DESC));
            add(mongo,"pipelines",index("ix_pipelines_project_updated","projectId").on("updatedAt",Direction.DESC).on("_id",Direction.DESC));
            add(mongo,"pipelines",index("ix_pipelines_project_environment","projectId").on("environment",Direction.ASC));
            add(mongo,"pipeline_runs",index("ix_runs_pipeline_order","pipelineId").on("orderingAt",Direction.DESC).on("createdAt",Direction.DESC).on("_id",Direction.DESC));
            add(mongo,"pipeline_runs",index("ix_runs_project_order","projectId").on("orderingAt",Direction.DESC).on("createdAt",Direction.DESC).on("_id",Direction.DESC));
            add(mongo,"pipeline_runs",index("ix_runs_project_time","projectId").on("startedAt",Direction.DESC).on("_id",Direction.DESC));
            add(mongo,"pipeline_runs",index("ix_runs_pipeline_status_time","pipelineId").on("status",Direction.ASC).on("startedAt",Direction.DESC).on("_id",Direction.DESC));
            add(mongo,"pipeline_runs",index("ix_runs_pipeline_pending_order","pipelineId").on("effectsPending",Direction.ASC).on("orderingAt",Direction.ASC));
            add(mongo,"pipeline_run_logs",index("ix_logs_project_time","projectId").on("createdAt",Direction.DESC));
            add(mongo,"incidents",index("ix_incidents_project_state_updated","projectId").on("state",Direction.ASC).on("updatedAt",Direction.DESC));
            add(mongo,"incidents",index("ix_incidents_project_updated","projectId").on("updatedAt",Direction.DESC).on("_id",Direction.DESC));
            add(mongo,"notifications",index("ix_notifications_user_time","userId").on("createdAt",Direction.DESC).on("_id",Direction.DESC));
            add(mongo,"notifications",index("ix_notifications_project_type_time","projectId").on("type",Direction.ASC).on("createdAt",Direction.DESC));
            add(mongo,"notifications",index("ix_notifications_pipeline","pipelineId"));
            add(mongo,"webhook_events",index("ix_webhook_received","receivedAt").on("_id",Direction.DESC));
            add(mongo,"audit_logs",index("ix_audit_resource_time","resourceType").on("resourceId",Direction.ASC).on("createdAt",Direction.DESC));
            add(mongo,"audit_logs",index("ix_audit_created","createdAt").on("_id",Direction.DESC));
        };
    }

    private static Index index(String name, String field) {
        return new Index().named(name).on(field, Direction.ASC);
    }

    private static void add(MongoTemplate mongo, String collection, Index index) {
        mongo.indexOps(collection).ensureIndex(index);
    }
}
