package com.flowsync.run;
import com.flowsync.alert.*;
import com.flowsync.common.Redactor;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.incident.*;
import com.flowsync.notification.NotificationService;
import com.flowsync.pipeline.Pipeline;
import java.time.Clock;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.*;
import org.springframework.transaction.support.TransactionTemplate;
@Service
public class RunEffectsDispatcher{
 private static final Logger LOG=LoggerFactory.getLogger(RunEffectsDispatcher.class);
 private final Set<String> queued=ConcurrentHashMap.newKeySet();
 private final ThreadPoolTaskExecutor executor;private final MongoTemplate mongo;private final TransactionTemplate tx;
 private final IncidentService incidents;private final NotificationService notifications;private final AlertBroadcaster broadcaster;
 private final AnalyticsCalculator calculator;private final FlowSyncProperties properties;private final Redactor redactor;
 public RunEffectsDispatcher(@Qualifier("alertExecutor")ThreadPoolTaskExecutor executor,MongoTemplate mongo,
  org.springframework.data.mongodb.MongoTransactionManager manager,IncidentService incidents,NotificationService notifications,
  AlertBroadcaster broadcaster,AnalyticsCalculator calculator,FlowSyncProperties properties,Redactor redactor){
  this.executor=executor;this.mongo=mongo;this.tx=new TransactionTemplate(manager);this.incidents=incidents;this.notifications=notifications;
  this.broadcaster=broadcaster;this.calculator=calculator;this.properties=properties;this.redactor=redactor;
  this.tx.setPropagationBehavior(org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRES_NEW);
 }
 @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
 public void committed(RunCommittedEvent event){dispatch(event.runId());}
 public void dispatch(String runId){
  if(!queued.add(runId))return;
  executor.execute(()->{
   try{List<AlertPayload> alerts=tx.execute(s->process(runId));if(alerts!=null)alerts.forEach(broadcaster::broadcast);}
   catch(RuntimeException e){LOG.error("Run post-processing deferred; runId={}",runId,redactor.safeThrowable(e));}
   finally{queued.remove(runId);}
  });
 }
 private List<AlertPayload> process(String runId){
  PipelineRun requested=mongo.findById(runId,PipelineRun.class);if(requested==null)return List.of();
  Pipeline p=mongo.findById(requested.getPipelineId(),Pipeline.class);if(p==null)return List.of();mongo.save(p);
  PipelineRun run=mongo.findOne(org.springframework.data.mongodb.core.query.Query.query(
   org.springframework.data.mongodb.core.query.Criteria.where("pipelineId").is(p.getId()).and("effectsPending").is(true))
   .with(org.springframework.data.domain.Sort.by("orderingAt","createdAt","id")).limit(1),PipelineRun.class);
  if(run==null)return List.of();
  List<AlertPayload> alerts=new ArrayList<>();
  List<PipelineRun> history=mongo.find(org.springframework.data.mongodb.core.query.Query.query(
   org.springframework.data.mongodb.core.query.Criteria.where("pipelineId").is(p.getId()).and("orderingAt").lte(run.getOrderingAt()))
   .with(RunQueryService.newest()).limit(properties.getAnalytics().getStreakWindowSize()),PipelineRun.class);
  for(PipelineRun.PendingEffect effect:run.getPendingEffects()){
   if(effect.isCompleted())continue;
   if(effect.getAttempt()!=run.getAttempt()){effect.setCompleted(true);continue;}
   PipelineRun snapshot=new PipelineRun();org.springframework.beans.BeanUtils.copyProperties(run,snapshot);snapshot.setStatus(effect.getStatus());
   if(!effect.getStatus().terminal()){snapshot.setCompletedAt(null);snapshot.setDurationSeconds(null);}
   IncidentDtos.Evaluation evaluated=new IncidentDtos.Evaluation(null,null);
   if(effect.getStatus()==run.getStatus()){
    var streak=calculator.streak(history,properties.getAnalytics().getStreakWindowSize());evaluated=incidents.evaluate(p,snapshot,history,streak);
   }
   if(evaluated.eventType()!=null)add(alerts,p,snapshot,effect,evaluated.eventType(),evaluated.eventType().equals("INCIDENT_CREATED")?"CRITICAL":"INFO",
    evaluated.eventType().equals("INCIDENT_CREATED")?p.getName()+" incident opened":p.getName()+" incident resolved",evaluated.incidentId());
   if(effect.getStatus()==PipelineStatus.SUCCESS&&effect.getStatus()==run.getStatus()
    &&history.stream().filter(r->r.getStatus().terminal()).findFirst().map(r->r.getId().equals(run.getId())).orElse(false)){
    var recovery=calculator.recovery(history,snapshot);
    if(recovery.isPresent()){var r=recovery.get();add(alerts,p,snapshot,effect,"PIPELINE_RECOVERED","INFO",
     p.getName()+" recovered after "+r.failedRunCount()+" failed runs ("+r.downtimeSeconds()+" seconds)",evaluated.incidentId());}
   }
   String type=effect.getStatus()==PipelineStatus.IN_PROGRESS?"PIPELINE_RUN_STARTED":effect.getStatus().terminal()?"PIPELINE_RUN_COMPLETED":"PIPELINE_RUN_UPDATED";
   String severity=effect.getStatus()==PipelineStatus.FAILED?"CRITICAL":effect.getStatus()==PipelineStatus.CANCELLED?"WARNING":"INFO";
   AlertPayload alert=payload(p,snapshot,effect,type,severity,p.getName()+" "+effect.getStatus().name().toLowerCase(Locale.ROOT).replace('_',' ')+" on "+Objects.toString(snapshot.getBranch(),"unknown branch"));
   if(effect.getStatus().terminal()||effect.getStatus()==PipelineStatus.IN_PROGRESS)notifications.create(alert,effect.getEffectId()+":"+type,evaluated.incidentId());
   alerts.add(alert);effect.setCompleted(true);
  }
  run.setEffectsPending(false);mongo.save(run);return alerts;
 }
 private void add(List<AlertPayload> list,Pipeline p,PipelineRun run,PipelineRun.PendingEffect e,String type,String severity,String message,String incidentId){
  AlertPayload a=payload(p,run,e,type,severity,message);notifications.create(a,e.getEffectId()+":"+type,incidentId);list.add(a);
 }
 private AlertPayload payload(Pipeline p,PipelineRun run,PipelineRun.PendingEffect e,String type,String severity,String message){
  return new AlertPayload(type,p.getProjectId(),p.getId(),p.getName(),run.getId(),e.getStatus(),run.getBranch(),run.getCommitSha(),run.getEnvironment(),run.getDurationSeconds(),severity,message,e.getOccurredAt());
 }
}
