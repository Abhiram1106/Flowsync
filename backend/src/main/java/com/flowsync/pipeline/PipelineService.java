package com.flowsync.pipeline;
import com.flowsync.audit.*;
import com.flowsync.common.*;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.project.Project;
import com.flowsync.run.*;
import com.flowsync.security.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
@Service
public class PipelineService {
    private final PipelineRepository pipelines;private final MongoTemplate mongo;private final ResourceAccessGuard guard;
    private final CryptoService crypto;private final AuditService audit;private final FlowSyncProperties properties;
    private final TransactionTemplate tx;private final RunQueryService runs;private final ResourceDeletionService deletion;
    public PipelineService(PipelineRepository pipelines,MongoTemplate mongo,ResourceAccessGuard guard,CryptoService crypto,
            AuditService audit,FlowSyncProperties properties,org.springframework.data.mongodb.MongoTransactionManager manager,
            RunQueryService runs,ResourceDeletionService deletion) {
        this.pipelines=pipelines;this.mongo=mongo;this.guard=guard;this.crypto=crypto;this.audit=audit;
        this.properties=properties;this.tx=new TransactionTemplate(manager);this.runs=runs;this.deletion=deletion;
    }
    public PipelineDtos.Created create(String projectId,PipelineDtos.Write input,UserPrincipal user,HttpServletRequest request) {
        String secret=crypto.randomToken(),token=crypto.randomToken();
        Pipeline p=tx.execute(status->{
            Project project=guard.requireProjectAccess(projectId,user);guard.requirePermission(user,Permission.CREATE_PIPELINE);
            if(!project.isActive())throw new FlowSyncException(ErrorCode.PROJECT_INACTIVE);
            mongo.save(project);
            Pipeline value=new Pipeline();value.setProjectId(projectId);apply(value,input);credentials(value,secret,token);
            pipelines.insert(value);audit.record(user,AuditLog.Action.PIPELINE_CREATE,"PIPELINE",value.getId(),Map.of(),AuditLog.Outcome.SUCCESS,request);
            return value;
        });
        PipelineDtos.View view=view(Objects.requireNonNull(p));
        return new PipelineDtos.Created(p.getId(),p.getName(),url(),secret,token,view);
    }
    public PipelineDtos.View get(String id,UserPrincipal user){return view(guard.requirePipelineAccess(id,user));}
    public PagedResponse<PipelineDtos.View> list(UserPrincipal user,String projectId,int page,int size,
            String search,Pipeline.Environment environment,PipelineStatus status) {
        List<String> ids;
        if(projectId!=null){guard.requireProjectAccess(projectId,user);ids=List.of(projectId);}else ids=guard.accessibleProjectIds(user);
        Query q=Query.query(Criteria.where("projectId").in(ids));
        if(environment!=null)q.addCriteria(Criteria.where("environment").is(environment));
        if(!QueryOptions.search(search).isEmpty())q.addCriteria(Criteria.where("name").regex(QueryOptions.literalSearch(search)));
        if(status!=null)q.addCriteria(Criteria.where("id").in(runs.pipelineIdsWithLatestStatus(ids,status)));
        return PagedResponse.query(mongo,q,QueryOptions.page(page,size,null,Set.of("updatedAt"),"updatedAt"),Pipeline.class,this::view);
    }
    public PipelineDtos.View update(String id,PipelineDtos.Write input,UserPrincipal user,HttpServletRequest request) {
        Pipeline p=tx.execute(s->{
            Pipeline value=guard.requirePipelineAccess(id,user);guard.requirePermission(user,Permission.EDIT_PIPELINE);
            apply(value,input);pipelines.save(value);
            audit.record(user,AuditLog.Action.PIPELINE_UPDATE,"PIPELINE",id,Map.of(),AuditLog.Outcome.SUCCESS,request);return value;
        });return view(Objects.requireNonNull(p));
    }
    public PipelineDtos.Rotated rotate(String id,UserPrincipal user,HttpServletRequest request) {
        String secret=crypto.randomToken(),token=crypto.randomToken();
        tx.executeWithoutResult(s->{
            Pipeline value=guard.requirePipelineAccess(id,user);guard.requirePermission(user,Permission.ROTATE_SECRET);
            credentials(value,secret,token);pipelines.save(value);
            audit.record(user,AuditLog.Action.SECRET_ROTATE,"PIPELINE",id,Map.of(),AuditLog.Outcome.SUCCESS,request);
        });
        return new PipelineDtos.Rotated(id,secret,token,secret.substring(secret.length()-4));
    }
    public void delete(String id,UserPrincipal user,HttpServletRequest request){deletion.pipeline(id,user,request);}
    private void credentials(Pipeline p,String secret,String token){
        p.setWebhookSecretEncrypted(crypto.encrypt(secret));p.setWebhookSecretLast4(secret.substring(secret.length()-4));p.setIngestTokenHash(crypto.sha256(token));
    }
    private void apply(Pipeline p,PipelineDtos.Write i){
        p.setName(i.name().strip());p.setProvider(i.provider());p.setRepositoryOwner(i.repositoryOwner().toLowerCase(Locale.ROOT));
        p.setRepositoryName(i.repositoryName().toLowerCase(Locale.ROOT));p.setWorkflowName(i.workflowName().strip());
        p.setEnvironment(i.environment());if(i.isActive()!=null)p.setActive(i.isActive());
    }
    public PipelineDtos.View view(Pipeline p){
        return new PipelineDtos.View(p.getId(),p.getProjectId(),p.getName(),p.getProvider(),p.getRepositoryOwner(),
                p.getRepositoryName(),p.getWorkflowName(),p.getEnvironment(),p.isActive(),url(),p.getWebhookSecretLast4(),
                p.getCreatedAt(),p.getUpdatedAt(),runs.latest(p),runs.counts(null,p.getId()).total());
    }
    private String url(){return properties.getWebhook().getPublicBaseUrl()+"/api/webhooks/github/actions";}
}
