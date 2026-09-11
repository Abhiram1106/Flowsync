package com.flowsync.unit;
import com.flowsync.run.*;import com.flowsync.support.TestFixtures;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RunTransitionPolicyTest{
 private NormalizedRunEvent event(PipelineStatus status,int attempt,Instant time){return new NormalizedRunEvent("42",status,null,null,null,null,null,null,null,time,null,time,null,attempt,new org.bson.Document());}
 @Test void neverRegressesCompletedOrNewerAttempt(){
  var policy=new RunTransitionPolicy();Instant now=Instant.now();var current=TestFixtures.run(PipelineStatus.SUCCESS,60,now);current.setProviderUpdatedAt(now);current.setAttempt(1);
  assertFalse(policy.accepts(current,event(PipelineStatus.QUEUED,1,now.plusSeconds(1))));
  assertTrue(policy.accepts(current,event(PipelineStatus.QUEUED,2,now.plusSeconds(1))));
  current.setAttempt(2);assertFalse(policy.accepts(current,event(PipelineStatus.FAILED,1,now.plusSeconds(1))));
  current.setStatus(PipelineStatus.IN_PROGRESS);assertFalse(policy.accepts(current,event(PipelineStatus.FAILED,2,now.minusSeconds(1))));
 }
}
