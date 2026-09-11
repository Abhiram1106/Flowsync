package com.flowsync.run;
import com.flowsync.alert.*;
import com.flowsync.common.Redactor;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.notification.NotificationService;
import com.flowsync.pipeline.Pipeline;
import java.time.*;
import java.util.List;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
@Component
public class LongRunningMonitor{
 private static final Logger LOG=LoggerFactory.getLogger(LongRunningMonitor.class);
 private final MongoTemplate mongo;private final AnalyticsService analytics;private final FlowSyncProperties properties;
 private final Clock clock;private final TransactionTemplate tx;private final NotificationService notifications;private final AlertBroadcaster broadcaster;private final ThreadPoolTaskExecutor executor;private final Redactor redactor;
 public LongRunningMonitor(MongoTemplate mongo,AnalyticsService analytics,FlowSyncProperties properties,Clock clock,
  org.springframework.data.mongodb.MongoTransactionManager manager,NotificationService notifications,AlertBroadcaster broadcaster,
  @Qualifier("alertExecutor")ThreadPoolTaskExecutor executor,Redactor redactor){
  this.mongo=mongo;this.analytics=analytics;this.properties=properties;this.clock=clock;this.tx=new TransactionTemplate(manager);
  this.notifications=notifications;this.broadcaster=broadcaster;this.executor=executor;this.redactor=redactor;
 }
 @Scheduled(fixedDelayString="$"+"{flowsync.analytics.long-running-scan-delay-ms}")public void scan(){
  List<PipelineRun> candidates=mongo.find(Query.query(Criteria.where("status").is(PipelineStatus.IN_PROGRESS).and("longRunningNotified").is(false)
   .and("startedAt").lt(clock.instant().minusSeconds(properties.getAnalytics().getLongRunningFloorSeconds()))).limit(100),PipelineRun.class);
  for(PipelineRun r:candidates)try{
   AlertPayload alert=tx.execute(s->detect(r.getId()));if(alert!=null)executor.execute(()->broadcaster.broadcast(alert));
  }catch(RuntimeException e){LOG.error("Long-running check deferred; runId={}",r.getId(),redactor.safeThrowable(e));}
 }
 private AlertPayload detect(String id){
  PipelineRun run=mongo.findById(id,PipelineRun.class);
  if(run==null||run.getStatus()!=PipelineStatus.IN_PROGRESS||run.isLongRunningNotified()||run.getStartedAt()==null)return null;
  var duration=analytics.internal(run.getPipelineId()).duration();double threshold=properties.getAnalytics().getLongRunningFloorSeconds();
  if(duration.available())threshold=Math.max(threshold,properties.getAnalytics().getLongRunningMultiplier()*duration.baselineSeconds());
  if(Duration.between(run.getStartedAt(),clock.instant()).getSeconds()<=threshold)return null;
  Pipeline p=mongo.findById(run.getPipelineId(),Pipeline.class);if(p==null)return null;mongo.save(p);
  AlertPayload alert=new AlertPayload("LONG_RUNNING_DETECTED",p.getProjectId(),p.getId(),p.getName(),run.getId(),run.getStatus(),run.getBranch(),
   run.getCommitSha(),run.getEnvironment(),null,"WARNING",p.getName()+" exceeded its expected running time",clock.instant());
  notifications.create(alert,"long-running:"+run.getId()+":"+run.getAttempt(),null);run.setLongRunningNotified(true);mongo.save(run);return alert;
 }
}
