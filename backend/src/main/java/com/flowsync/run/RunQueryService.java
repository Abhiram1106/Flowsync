package com.flowsync.run;
import com.flowsync.common.*;
import com.flowsync.pipeline.Pipeline;
import com.flowsync.security.*;
import java.time.Instant;
import java.util.*;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
@Service
public class RunQueryService{
    private final MongoTemplate mongo;private final ResourceAccessGuard guard;
    public RunQueryService(MongoTemplate mongo,ResourceAccessGuard guard){this.mongo=mongo;this.guard=guard;}
    public PagedResponse<RunDtos.View> list(UserPrincipal user,RunDtos.Filter f){
        QueryOptions.dateRange(f.from(),f.to());
        Query q=scope(user,f.projectId(),f.pipelineId());
        if(f.status()!=null)q.addCriteria(Criteria.where("status").is(f.status()));
        if(f.environment()!=null)q.addCriteria(Criteria.where("environment").is(f.environment()));
        if(f.branch()!=null&&!f.branch().isBlank())q.addCriteria(Criteria.where("branch").is(QueryOptions.search(f.branch())));
        if(f.from()!=null||f.to()!=null){Criteria c=Criteria.where("startedAt");if(f.from()!=null)c.gte(f.from());if(f.to()!=null)c.lt(f.to());q.addCriteria(c);}
        return PagedResponse.query(mongo,q,QueryOptions.page(f.page(),f.size(),f.sort(),Set.of("startedAt","createdAt","durationSeconds"),"startedAt"),PipelineRun.class,RunDtos.View::from);
    }
    public RunDtos.View detail(String pipelineId,String runId,UserPrincipal user){
        guard.requirePipelineAccess(pipelineId,user);PipelineRun run=guard.requireRunAccess(runId,user);
        if(!pipelineId.equals(run.getPipelineId()))throw new FlowSyncException(ErrorCode.RUN_NOT_FOUND);
        return RunDtos.View.from(run);
    }
    public PagedResponse<RunDtos.Log> logs(String runId,UserPrincipal user,int page,int size){
        guard.requireRunAccess(runId,user);guard.requirePermission(user,Permission.VIEW_LOG);
        return PagedResponse.query(mongo,Query.query(Criteria.where("pipelineRunId").is(runId)),
                QueryOptions.page(page,size,"createdAt,asc",Set.of("createdAt"),"createdAt"),PipelineRunLog.class,RunDtos.Log::from);
    }
    public RunDtos.LatestStatus latest(String id,UserPrincipal user){return latest(guard.requirePipelineAccess(id,user));}
    public RunDtos.LatestStatus latest(Pipeline p){
        PipelineRun r=mongo.findOne(Query.query(Criteria.where("pipelineId").is(p.getId())).with(newest()).limit(1),PipelineRun.class);
        return r==null?new RunDtos.LatestStatus(p.getId(),p.getName(),PipelineStatus.UNKNOWN,null,null,null,null,null,null,false):
                new RunDtos.LatestStatus(p.getId(),p.getName(),r.getStatus(),r.getBranch(),r.getCommitSha(),r.getStartedAt(),r.getCompletedAt(),r.getDurationSeconds(),r.getId(),true);
    }
    public Query scope(UserPrincipal user,String projectId,String pipelineId){
        List<String> projects=projectId==null?guard.accessibleProjectIds(user):List.of(guard.requireProjectAccess(projectId,user).getId());
        if(pipelineId!=null){
            Pipeline p=guard.requirePipelineAccess(pipelineId,user);
            if(projectId!=null&&!projectId.equals(p.getProjectId()))throw new FlowSyncException(ErrorCode.PIPELINE_NOT_FOUND);
            return Query.query(Criteria.where("pipelineId").is(pipelineId).and("projectId").in(projects));
        }
        return Query.query(Criteria.where("projectId").in(projects));
    }
    public List<PipelineRun> history(String pipelineId,int limit){
        return mongo.find(Query.query(Criteria.where("pipelineId").is(pipelineId)).with(newest()).limit(limit),PipelineRun.class);
    }
    public RunDtos.Counts counts(String projectId,String pipelineId){
        Criteria c=pipelineId!=null?Criteria.where("pipelineId").is(pipelineId):Criteria.where("projectId").is(projectId);
        List<Document> groups=mongo.aggregate(Aggregation.newAggregation(Aggregation.match(c),
                Aggregation.group("status").count().as("count").max("updatedAt").as("last")),PipelineRun.class,Document.class).getMappedResults();
        long total=0,success=0,failed=0,running=0,queued=0;Instant last=null;
        for(Document d:groups){
            long n=((Number)d.get("count")).longValue();total+=n;
            String status=d.getString("_id");
            if("SUCCESS".equals(status))success=n;if("FAILED".equals(status))failed=n;
            if("IN_PROGRESS".equals(status))running=n;if("QUEUED".equals(status))queued=n;
            if(d.getDate("last")!=null&&(last==null||d.getDate("last").toInstant().isAfter(last)))last=d.getDate("last").toInstant();
        }
        return new RunDtos.Counts(total,success,failed,running,queued,last);
    }
    public List<String> pipelineIdsWithLatestStatus(List<String> projectIds,PipelineStatus status){
        List<Document> groups=mongo.aggregate(Aggregation.newAggregation(
                Aggregation.match(Criteria.where("projectId").in(projectIds)),Aggregation.sort(newest()),
                Aggregation.group("pipelineId").first("status").as("status"),Aggregation.match(Criteria.where("status").is(status.name()))),
                PipelineRun.class,Document.class).getMappedResults();
        List<String> result=new ArrayList<>(groups.stream().map(d->d.getString("_id")).toList());
        if(status==PipelineStatus.UNKNOWN){
            List<Pipeline> all=mongo.find(Query.query(Criteria.where("projectId").in(projectIds)),Pipeline.class);
            for(Pipeline p:all)if(!mongo.exists(Query.query(Criteria.where("pipelineId").is(p.getId())),PipelineRun.class))result.add(p.getId());
        }
        return result;
    }
    public static Sort newest(){return Sort.by(Sort.Direction.DESC,"orderingAt","createdAt","id");}
}
