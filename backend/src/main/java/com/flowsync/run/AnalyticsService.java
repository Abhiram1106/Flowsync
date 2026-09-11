package com.flowsync.run;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.security.*;
import java.time.Clock;
import java.util.*;
import org.springframework.stereotype.Service;
@Service
public class AnalyticsService{
 private final AnalyticsCalculator calculator;private final RunQueryService runs;private final ResourceAccessGuard guard;
 private final Clock clock;private final FlowSyncProperties properties;
 private final org.springframework.data.mongodb.core.MongoTemplate mongo;
 public AnalyticsService(AnalyticsCalculator calculator,RunQueryService runs,ResourceAccessGuard guard,Clock clock,FlowSyncProperties properties,
  org.springframework.data.mongodb.core.MongoTemplate mongo){
  this.calculator=calculator;this.runs=runs;this.guard=guard;this.clock=clock;this.properties=properties;
  this.mongo=mongo;
 }
 public AnalyticsDtos.Analytics get(String id,UserPrincipal user){guard.requirePipelineAccess(id,user);return internal(id);}
 public AnalyticsDtos.Analytics internal(String id){
  var policy=properties.getAnalytics();Map<String,PipelineRun> selected=new LinkedHashMap<>();
  runs.history(id,policy.getStreakWindowSize()).forEach(r->selected.put(r.getId(),r));
  var health=org.springframework.data.mongodb.core.query.Query.query(org.springframework.data.mongodb.core.query.Criteria.where("pipelineId").is(id)
   .and("status").in(PipelineStatus.SUCCESS,PipelineStatus.FAILED).and("startedAt").gte(clock.instant().minus(java.time.Duration.ofDays(policy.getLookbackDays()))).lte(clock.instant()))
   .with(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,"startedAt","id")).limit(policy.getWindowSize());
  var duration=org.springframework.data.mongodb.core.query.Query.query(org.springframework.data.mongodb.core.query.Criteria.where("pipelineId").is(id).and("status").is(PipelineStatus.SUCCESS))
   .with(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,"startedAt","id")).limit(policy.getCurrentDurationSamples()+policy.getBaselineWindowSize());
  mongo.find(health,PipelineRun.class).forEach(r->selected.put(r.getId(),r));mongo.find(duration,PipelineRun.class).forEach(r->selected.put(r.getId(),r));
  return calculator.calculate(new ArrayList<>(selected.values()),clock.instant(),policy);
 }
 public List<AnalyticsDtos.Comparison> compare(String ids,UserPrincipal user){
  List<String> list=Arrays.stream(ids.split(",",-1)).distinct().toList();
  if(list.isEmpty()||list.size()>4)throw new com.flowsync.common.FlowSyncException(com.flowsync.common.ErrorCode.INVALID_FILTER);
  return list.stream().map(id->{var p=guard.requirePipelineAccess(id,user);return new AnalyticsDtos.Comparison(id,p.getName(),internal(id));}).toList();
 }
}
