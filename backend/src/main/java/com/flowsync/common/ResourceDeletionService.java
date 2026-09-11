package com.flowsync.common;
import com.flowsync.audit.*;
import com.flowsync.pipeline.Pipeline;
import com.flowsync.project.Project;
import com.flowsync.run.PipelineRun;
import com.flowsync.security.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ResourceDeletionService {
    private final MongoTemplate mongo;private final ResourceAccessGuard guard;private final AuditService audit;
    private final ApplicationEventPublisher events;
    public ResourceDeletionService(MongoTemplate mongo,ResourceAccessGuard guard,AuditService audit,ApplicationEventPublisher events){
        this.mongo=mongo;this.guard=guard;this.audit=audit;this.events=events;
    }
    @Transactional
    public void project(String id,UserPrincipal user,HttpServletRequest request){
        Project project=guard.requireProjectAccess(id,user);guard.requirePermission(user,Permission.DELETE_PROJECT);
        mongo.save(project);
        List<Pipeline> children=mongo.find(Query.query(Criteria.where("projectId").is(id)),Pipeline.class);
        long count=0;
        for(Pipeline p:children)count+=deletePipeline(p);
        mongo.remove(project);
        audit.record(user,AuditLog.Action.PROJECT_DELETE,"PROJECT",id,Map.of("pipelineCount",children.size(),"runCount",count),AuditLog.Outcome.SUCCESS,request);
        events.publishEvent(new ResourceDeleted("PROJECT",id));
    }
    @Transactional
    public void pipeline(String id,UserPrincipal user,HttpServletRequest request){
        Pipeline p=guard.requirePipelineAccess(id,user);guard.requirePermission(user,Permission.DELETE_PIPELINE);
        long count=deletePipeline(p);
        audit.record(user,AuditLog.Action.PIPELINE_DELETE,"PIPELINE",id,Map.of("runCount",count),AuditLog.Outcome.SUCCESS,request);
    }
    private long deletePipeline(Pipeline p){
        // Lock the same versioned pipeline document used by ingestion before removing descendants.
        mongo.save(p);
        Query runs=Query.query(Criteria.where("pipelineId").is(p.getId()));
        List<String> ids=mongo.find(runs,PipelineRun.class).stream().map(PipelineRun::getId).toList();
        for(int offset=0;offset<ids.size();offset+=500){
            mongo.remove(Query.query(Criteria.where("pipelineRunId").in(ids.subList(offset,Math.min(ids.size(),offset+500)))),"pipeline_run_logs");
        }
        mongo.remove(runs,PipelineRun.class);
        mongo.remove(Query.query(Criteria.where("pipelineId").is(p.getId())),"incidents");
        mongo.remove(Query.query(Criteria.where("pipelineId").is(p.getId())),"notifications");
        // Retain webhook/audit metadata as explicitly identified historical records.
        mongo.remove(p);
        events.publishEvent(new ResourceDeleted("PIPELINE",p.getId()));
        return ids.size();
    }
    public record ResourceDeleted(String target,String id){}
}
