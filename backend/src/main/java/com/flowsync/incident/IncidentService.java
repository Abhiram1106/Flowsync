package com.flowsync.incident;
import com.flowsync.audit.*;
import com.flowsync.auth.User;
import com.flowsync.common.*;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.pipeline.Pipeline;
import com.flowsync.run.*;
import com.flowsync.security.*;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.util.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class IncidentService{
 private final IncidentRepository repository;private final MongoTemplate mongo;private final ResourceAccessGuard guard;
 private final AuditService audit;private final Clock clock;private final FlowSyncProperties properties;private final Redactor redactor;
 public IncidentService(IncidentRepository repository,MongoTemplate mongo,ResourceAccessGuard guard,AuditService audit,Clock clock,FlowSyncProperties properties,Redactor redactor){
  this.repository=repository;this.mongo=mongo;this.guard=guard;this.audit=audit;this.clock=clock;this.properties=properties;this.redactor=redactor;
 }
 public IncidentDtos.Evaluation evaluate(Pipeline pipeline,PipelineRun run,List<PipelineRun> history,AnalyticsDtos.Streak streak){
  Incident active=repository.findFirstByPipelineIdAndStateIn(pipeline.getId(),List.of(Incident.State.OPEN,Incident.State.ACKNOWLEDGED)).orElse(null);
  List<PipelineRun> terminal=AnalyticsCalculator.ordered(history).stream().filter(r->r.getStatus().terminal()).toList();
  if(terminal.isEmpty()||!terminal.getFirst().getId().equals(run.getId()))return new IncidentDtos.Evaluation(active==null?null:active.getId(),null);
  if(run.getStatus()==PipelineStatus.FAILED){
   if(active==null&&streak.currentFailureStreak()>=properties.getIncident().getFailureThreshold()){
    active=new Incident();active.setPipelineId(pipeline.getId());active.setProjectId(pipeline.getProjectId());active.setEnvironment(run.getEnvironment());
    active.setTitle(pipeline.getName()+" repeated failures");active.setFailureCount(streak.currentFailureStreak());
    PipelineRun first=terminal.get(streak.currentFailureStreak()-1);active.setFirstFailureRunId(first.getId());active.setFirstOccurredAt(first.getStartedAt());
    active.setLatestFailureRunId(run.getId());active.setLatestOccurredAt(run.getStartedAt());repository.insert(active);
    audit.record(null,AuditLog.Action.INCIDENT_CREATE,"INCIDENT",active.getId(),Map.of("automatic",true),AuditLog.Outcome.SUCCESS,null);
    return new IncidentDtos.Evaluation(active.getId(),"INCIDENT_CREATED");
   }
   if(active!=null&&!run.getId().equals(active.getLatestFailureRunId())){
    active.setFailureCount(active.getFailureCount()+1);active.setLatestFailureRunId(run.getId());active.setLatestOccurredAt(run.getStartedAt());repository.save(active);
   }
  }else if(run.getStatus()==PipelineStatus.SUCCESS&&active!=null){
   active.setState(Incident.State.RESOLVED);active.setResolvedAutomatically(true);active.setResolvedByRunId(run.getId());
   active.setResolvedAt(run.getCompletedAt()==null?clock.instant():run.getCompletedAt());repository.save(active);
   audit.record(null,AuditLog.Action.INCIDENT_RESOLVE,"INCIDENT",active.getId(),Map.of("automatic",true),AuditLog.Outcome.SUCCESS,null);
   return new IncidentDtos.Evaluation(active.getId(),"INCIDENT_RESOLVED");
  }
  return new IncidentDtos.Evaluation(active==null?null:active.getId(),null);
 }
 public PagedResponse<IncidentDtos.View> list(UserPrincipal user,Incident.State state,String pipelineId,Pipeline.Environment environment,int page,int size){
  Query q=Query.query(Criteria.where("projectId").in(guard.accessibleProjectIds(user)));
  if(pipelineId!=null){guard.requirePipelineAccess(pipelineId,user);q.addCriteria(Criteria.where("pipelineId").is(pipelineId));}
  if(state!=null)q.addCriteria(Criteria.where("state").is(state));if(environment!=null)q.addCriteria(Criteria.where("environment").is(environment));
  return PagedResponse.query(mongo,q,QueryOptions.page(page,size,null,Set.of("updatedAt"),"updatedAt"),Incident.class,IncidentDtos.View::from);
 }
 public IncidentDtos.View get(String id,UserPrincipal user){return IncidentDtos.View.from(guard.requireIncidentAccess(id,user));}
 @Transactional public IncidentDtos.View acknowledge(String id,UserPrincipal user,HttpServletRequest request){
  Incident i=guard.requireIncidentAccess(id,user);guard.requirePermission(user,Permission.MANAGE_INCIDENT);
  if(i.getState()!=Incident.State.OPEN)throw new FlowSyncException(ErrorCode.INVALID_INCIDENT_TRANSITION);
  i.setState(Incident.State.ACKNOWLEDGED);i.setAcknowledgedBy(user.getId());i.setAcknowledgedAt(clock.instant());repository.save(i);
  audit.record(user,AuditLog.Action.INCIDENT_ACKNOWLEDGE,"INCIDENT",id,Map.of(),AuditLog.Outcome.SUCCESS,request);return IncidentDtos.View.from(i);
 }
 @Transactional public IncidentDtos.View resolve(String id,UserPrincipal user,HttpServletRequest request){
  Incident i=guard.requireIncidentAccess(id,user);guard.requirePermission(user,Permission.MANAGE_INCIDENT);
  if(i.getState()==Incident.State.RESOLVED)throw new FlowSyncException(ErrorCode.INVALID_INCIDENT_TRANSITION);
  i.setState(Incident.State.RESOLVED);i.setResolvedAutomatically(false);i.setResolvedByUserId(user.getId());i.setResolvedAt(clock.instant());repository.save(i);
  audit.record(user,AuditLog.Action.INCIDENT_RESOLVE,"INCIDENT",id,Map.of("automatic",false),AuditLog.Outcome.SUCCESS,request);return IncidentDtos.View.from(i);
 }
 @Transactional public IncidentDtos.View note(String id,IncidentDtos.AddNote input,UserPrincipal user,HttpServletRequest request){
  Incident i=guard.requireIncidentAccess(id,user);guard.requirePermission(user,Permission.MANAGE_INCIDENT);
  if(i.getNotes().size()>=properties.getIncident().getMaximumNotes()||input.body().length()>properties.getIncident().getMaximumNoteLength())throw new FlowSyncException(ErrorCode.RESOURCE_CONFLICT);
  User author=mongo.findById(user.getId(),User.class);
  i.getNotes().add(new Incident.Note(user.getId(),author==null?user.getId():author.getName(),redactor.text(input.body().strip(),properties.getIncident().getMaximumNoteLength()),clock.instant()));
  repository.save(i);audit.record(user,AuditLog.Action.INCIDENT_NOTE,"INCIDENT",id,Map.of(),AuditLog.Outcome.SUCCESS,request);return IncidentDtos.View.from(i);
 }
}
