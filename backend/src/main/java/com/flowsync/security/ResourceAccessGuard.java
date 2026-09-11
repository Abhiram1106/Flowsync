package com.flowsync.security;

import com.flowsync.common.ErrorCode;
import com.flowsync.common.FlowSyncException;
import com.flowsync.incident.Incident;
import com.flowsync.pipeline.Pipeline;
import com.flowsync.project.Project;
import com.flowsync.run.PipelineRun;
import java.util.List;
import java.util.Objects;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

@Component
public class ResourceAccessGuard {
    private final MongoTemplate mongo;
    public ResourceAccessGuard(MongoTemplate mongo) { this.mongo = mongo; }

    public Project requireProjectAccess(String projectId, UserPrincipal user) {
        Project project = find(projectId, Project.class, ErrorCode.PROJECT_NOT_FOUND);
        if (!owns(project, user)) { throw missing(ErrorCode.PROJECT_NOT_FOUND); }
        return project;
    }

    public Pipeline requirePipelineAccess(String pipelineId, UserPrincipal user) {
        Pipeline pipeline = find(pipelineId, Pipeline.class, ErrorCode.PIPELINE_NOT_FOUND);
        Project project = projectOrNull(pipeline.getProjectId());
        if (!owns(project, user)) { throw missing(ErrorCode.PIPELINE_NOT_FOUND); }
        return pipeline;
    }

    public PipelineRun requireRunAccess(String runId, UserPrincipal user) {
        PipelineRun run = find(runId, PipelineRun.class, ErrorCode.RUN_NOT_FOUND);
        Pipeline pipeline = validId(run.getPipelineId()) ? mongo.findById(run.getPipelineId(), Pipeline.class) : null;
        if (pipeline == null || !Objects.equals(pipeline.getProjectId(), run.getProjectId())
                || !owns(projectOrNull(pipeline.getProjectId()), user)) { throw missing(ErrorCode.RUN_NOT_FOUND); }
        return run;
    }

    public Incident requireIncidentAccess(String incidentId, UserPrincipal user) {
        Incident incident = find(incidentId, Incident.class, ErrorCode.INCIDENT_NOT_FOUND);
        Pipeline pipeline = validId(incident.getPipelineId()) ? mongo.findById(incident.getPipelineId(), Pipeline.class) : null;
        if (pipeline == null || !Objects.equals(pipeline.getProjectId(), incident.getProjectId())
                || !owns(projectOrNull(pipeline.getProjectId()), user)) { throw missing(ErrorCode.INCIDENT_NOT_FOUND); }
        return incident;
    }

    public Criteria projectScope(UserPrincipal user) {
        authenticated(user);
        return user.getRole() == Role.ADMIN ? new Criteria() : Criteria.where("ownerId").is(user.getId());
    }

    public Criteria notificationScope(UserPrincipal user) {
        authenticated(user);
        return Criteria.where("userId").is(user.getId());
    }

    public com.flowsync.notification.Notification requireNotificationAccess(String id,UserPrincipal user) {
        authenticated(user);
        var value=find(id,com.flowsync.notification.Notification.class,ErrorCode.NOTIFICATION_NOT_FOUND);
        if(!user.getId().equals(value.getUserId()))throw missing(ErrorCode.NOTIFICATION_NOT_FOUND);
        return value;
    }

    public Criteria deliveryScope(UserPrincipal user) {
        authenticated(user);
        if(user.getRole()==Role.ADMIN)return new Criteria();
        var pipelines=mongo.find(Query.query(Criteria.where("projectId").in(accessibleProjectIds(user))),Pipeline.class);
        return Criteria.where("pipelineId").in(pipelines.stream().map(Pipeline::getId).toList());
    }

    public com.flowsync.webhook.WebhookEvent requireDeliveryAccess(String id,UserPrincipal user) {
        authenticated(user);
        var value=find(id,com.flowsync.webhook.WebhookEvent.class,ErrorCode.WEBHOOK_DELIVERY_NOT_FOUND);
        if(user.getRole()!=Role.ADMIN) {
            try { requirePipelineAccess(value.getPipelineId(),user); }
            catch(FlowSyncException exception) { throw missing(ErrorCode.WEBHOOK_DELIVERY_NOT_FOUND); }
        }
        return value;
    }

    public List<String> accessibleProjectIds(UserPrincipal user) {
        Query query = Query.query(projectScope(user));
        query.fields().include("id");
        return mongo.find(query, Project.class).stream().map(Project::getId).toList();
    }

    public void requirePermission(UserPrincipal user, Permission permission) {
        authenticated(user);
        if (!user.getRole().allows(permission)) { throw new FlowSyncException(ErrorCode.ACCESS_DENIED); }
    }

    private boolean owns(Project project, UserPrincipal user) {
        authenticated(user);
        return project != null && (user.getRole() == Role.ADMIN || user.getId().equals(project.getOwnerId()));
    }
    private Project projectOrNull(String id) { return validId(id) ? mongo.findById(id, Project.class) : null; }
    private <T> T find(String id, Class<T> type, ErrorCode code) {
        if (!validId(id)) { throw missing(code); }
        T found = mongo.findById(id, type);
        if (found == null) { throw missing(code); }
        return found;
    }
    private boolean validId(String id) { return id != null && ObjectId.isValid(id); }
    private FlowSyncException missing(ErrorCode code) { return new FlowSyncException(code); }
    private void authenticated(UserPrincipal user) {
        if (user == null) { throw new FlowSyncException(ErrorCode.AUTHENTICATION_REQUIRED); }
    }
}
