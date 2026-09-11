package com.flowsync.run;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
@Component
public class PendingEffectsRecoveryJob{
 private final MongoTemplate mongo;private final RunEffectsDispatcher dispatcher;
 public PendingEffectsRecoveryJob(MongoTemplate mongo,RunEffectsDispatcher dispatcher){this.mongo=mongo;this.dispatcher=dispatcher;}
 @Scheduled(fixedDelay=15000)public void recover(){
  mongo.find(Query.query(Criteria.where("effectsPending").is(true)).with(Sort.by("updatedAt")).limit(100),PipelineRun.class).forEach(r->dispatcher.dispatch(r.getId()));
 }
}
