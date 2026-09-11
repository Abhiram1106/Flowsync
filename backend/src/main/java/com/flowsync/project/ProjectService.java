package com.flowsync.project;
import com.flowsync.audit.*;
import com.flowsync.common.*;
import com.flowsync.pipeline.Pipeline;
import com.flowsync.run.*;
import com.flowsync.security.*;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.util.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
@Service
public class ProjectService {
    private final ProjectRepository projects; private final SlugService slugs; private final MongoTemplate mongo;
    private final ResourceAccessGuard guard; private final AuditService audit; private final TransactionTemplate tx;
    private final ResourceDeletionService deletion; private final RunQueryService runs; private final Clock clock;
    public ProjectService(ProjectRepository projects,SlugService slugs,MongoTemplate mongo,ResourceAccessGuard guard,
            AuditService audit,org.springframework.data.mongodb.MongoTransactionManager manager,
            ResourceDeletionService deletion,RunQueryService runs,Clock clock) {
        this.projects=projects;this.slugs=slugs;this.mongo=mongo;this.guard=guard;this.audit=audit;
        this.tx=new TransactionTemplate(manager);this.deletion=deletion;this.runs=runs;this.clock=clock;
    }
    public ProjectDtos.View create(ProjectDtos.Write input,UserPrincipal user,HttpServletRequest request) {
        guard.requirePermission(user,Permission.CREATE_PROJECT);
        for(int attempt=0;attempt<5;attempt++) {
            try {
                Project p=tx.execute(status->{
                    Project value=new Project(); value.setOwnerId(user.getId());
                    value.setSlug(slugs.available(input.name(),s->projects.existsByOwnerIdAndSlug(user.getId(),s)));
                    apply(value,input); projects.insert(value);
                    audit.record(user,AuditLog.Action.PROJECT_CREATE,"PROJECT",value.getId(),Map.of(),AuditLog.Outcome.SUCCESS,request);
                    return value;
                });
                return view(Objects.requireNonNull(p));
            } catch(DuplicateKeyException conflict) { if(attempt==4) throw new FlowSyncException(ErrorCode.RESOURCE_CONFLICT); }
        }
        throw new FlowSyncException(ErrorCode.RESOURCE_CONFLICT);
    }
    public PagedResponse<ProjectDtos.View> list(UserPrincipal user,int page,int size,String search) {
        Query q=Query.query(guard.projectScope(user));
        if(!QueryOptions.search(search).isEmpty()) q.addCriteria(Criteria.where("name").regex(QueryOptions.literalSearch(search)));
        return PagedResponse.query(mongo,q,QueryOptions.page(page,size,null,Set.of("updatedAt"),"updatedAt"),Project.class,this::view);
    }
    public ProjectDtos.View get(String id,UserPrincipal user) {return view(guard.requireProjectAccess(id,user));}
    public ProjectDtos.View update(String id,ProjectDtos.Write input,UserPrincipal user,HttpServletRequest request) {
        Project p=tx.execute(status->{
            Project found=guard.requireProjectAccess(id,user);guard.requirePermission(user,Permission.EDIT_PROJECT);
            apply(found,input);projects.save(found);
            audit.record(user,AuditLog.Action.PROJECT_UPDATE,"PROJECT",id,Map.of(),AuditLog.Outcome.SUCCESS,request);
            return found;
        });
        return view(Objects.requireNonNull(p));
    }
    public void delete(String id,UserPrincipal user,HttpServletRequest request){deletion.project(id,user,request);}
    private void apply(Project p,ProjectDtos.Write input) {
        p.setName(input.name().strip());p.setDescription(input.description());p.setRepositoryUrl(input.repositoryUrl());
        if(input.isActive()!=null)p.setActive(input.isActive());p.setUpdatedAt(clock.instant());
    }
    public ProjectDtos.View view(Project p) {
        List<Pipeline> pipelines=mongo.find(Query.query(Criteria.where("projectId").is(p.getId())),Pipeline.class);
        RunDtos.Counts counts=runs.counts(p.getId(),null);
        long running=pipelines.stream().filter(v->runs.latest(v).status()==PipelineStatus.IN_PROGRESS).count();
        return new ProjectDtos.View(p.getId(),p.getOwnerId(),p.getName(),p.getDescription(),p.getSlug(),p.getRepositoryUrl(),
                p.isActive(),p.getCreatedAt(),p.getUpdatedAt(),pipelines.size(),counts.total(),counts.success(),counts.failed(),
                running,pipelines.stream().map(Pipeline::getEnvironment).distinct().toList(),counts.lastActivityAt());
    }
}
