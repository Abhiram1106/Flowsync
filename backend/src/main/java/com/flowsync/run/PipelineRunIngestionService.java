package com.flowsync.run;
import com.flowsync.common.*;
import com.flowsync.pipeline.Pipeline;
import com.flowsync.project.Project;
import com.flowsync.webhook.WebhookEvent;
import java.time.*;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class PipelineRunIngestionService {
 private final MongoTemplate mongo;private final PipelineRunRepository runs;private final PipelineRunLogRepository logs;
 private final RunTransitionPolicy transitions;private final Clock clock;private final ApplicationEventPublisher events;
 public PipelineRunIngestionService(MongoTemplate mongo,PipelineRunRepository runs,PipelineRunLogRepository logs,
  RunTransitionPolicy transitions,Clock clock,ApplicationEventPublisher events){
  this.mongo=mongo;this.runs=runs;this.logs=logs;this.transitions=transitions;this.clock=clock;this.events=events;
 }
 @Transactional
 public Outcome ingest(Pipeline verified,NormalizedRunEvent e,WebhookEvent delivery,long startedNanos){
  Pipeline p=mongo.findById(verified.getId(),Pipeline.class);
  if(p==null)throw new FlowSyncException(ErrorCode.PIPELINE_NOT_REGISTERED);
  // Credential rotation or metadata update between verification and commit forces a safe retry.
  if(!java.util.Objects.equals(p.getVersion(),verified.getVersion()))throw new FlowSyncException(ErrorCode.RESOURCE_CONFLICT);
  Project project=mongo.findById(p.getProjectId(),Project.class);
  if(project==null||!project.isActive()||!p.isActive())throw new FlowSyncException(ErrorCode.PIPELINE_INACTIVE);
  mongo.save(p);
  PipelineRun run=runs.findByPipelineIdAndExternalRunId(p.getId(),e.externalRunId()).orElse(null);
  boolean changed=transitions.accepts(run,e);
  if(changed){
   PipelineStatus previous=run==null?null:run.getStatus();
   if(run==null){run=new PipelineRun();run.setPipelineId(p.getId());run.setProjectId(p.getProjectId());run.setExternalRunId(e.externalRunId());}
   boolean newAttempt=e.attempt()>run.getAttempt();
   if(newAttempt){run.setStartedAt(null);run.setLongRunningNotified(false);}
   run.setEnvironment(p.getEnvironment());run.setStatus(e.status());run.setRawStatus(e.rawStatus());run.setRawConclusion(e.rawConclusion());
   run.setBranch(e.branch());run.setCommitSha(e.commitSha());run.setCommitMessage(e.commitMessage());
   run.setTriggeredBy(e.triggeredBy());run.setRunUrl(e.runUrl());run.setFailureReason(e.failureReason());run.setAttempt(e.attempt());
   if(e.startedAt()!=null)run.setStartedAt(e.startedAt());
   if(run.getStartedAt()!=null)run.setOrderingAt(run.getStartedAt());
   else if(run.getOrderingAt()==null||newAttempt)run.setOrderingAt(clock.instant());
   run.setCompletedAt(e.status().terminal()?e.completedAt():null);run.setProviderUpdatedAt(e.providerUpdatedAt());
   Long duration=null;
   if(e.status().terminal()&&run.getStartedAt()!=null&&run.getCompletedAt()!=null&&!run.getCompletedAt().isBefore(run.getStartedAt()))
    duration=Duration.between(run.getStartedAt(),run.getCompletedAt()).getSeconds();
   run.setDurationSeconds(duration);
   if(previous!=e.status()||newAttempt){
    PipelineRun.PendingEffect effect=new PipelineRun.PendingEffect();effect.setEffectId(UUID.randomUUID().toString());
    effect.setPreviousStatus(previous);effect.setStatus(e.status());effect.setAttempt(e.attempt());effect.setOccurredAt(clock.instant());
    run.getPendingEffects().removeIf(PipelineRun.PendingEffect::isCompleted);
    if(run.getPendingEffects().size()>=100)throw new FlowSyncException(ErrorCode.SERVICE_UNAVAILABLE);
    run.getPendingEffects().add(effect);run.setEffectsPending(true);
   }
   runs.save(run);
  }
  PipelineRunLog log=new PipelineRunLog();log.setPipelineRunId(run.getId());log.setStatus(e.status());
  log.setProjectId(p.getProjectId());log.setPipelineId(p.getId());
  log.setMessage(changed?"Pipeline state stored":"Stale or repeated transition ignored");
  log.setLogLevel(e.status()==PipelineStatus.FAILED?PipelineRunLog.Level.ERROR:PipelineRunLog.Level.INFO);
  log.setRawPayload(e.redactedPayload());logs.insert(log);
  delivery.setProcessed(true);delivery.setHttpStatus(200);delivery.setSignatureValid(true);
  delivery.setProcessingDurationMs((System.nanoTime()-startedNanos)/1000000);mongo.insert(delivery);
  if(changed)events.publishEvent(new RunCommittedEvent(run.getId()));
  return new Outcome(run.getId(),changed);
 }
 public record Outcome(String runId,boolean changed){}
}
