package com.flowsync.dashboard;
import com.flowsync.audit.AuditLog;
import com.flowsync.common.*;
import com.flowsync.incident.*;
import com.flowsync.notification.Notification;
import com.flowsync.pipeline.Pipeline;
import com.flowsync.project.*;
import com.flowsync.run.*;
import com.flowsync.security.*;
import com.flowsync.webhook.WebhookEvent;
import java.time.*;
import java.util.*;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
@Service
public class DashboardService{
 private final MongoTemplate mongo;private final ResourceAccessGuard guard;private final AnalyticsService analytics;
 private final RunQueryService runs;private final ProjectService projects;private final Clock clock;
 public DashboardService(MongoTemplate mongo,ResourceAccessGuard guard,AnalyticsService analytics,RunQueryService runs,ProjectService projects,Clock clock){
  this.mongo=mongo;this.guard=guard;this.analytics=analytics;this.runs=runs;this.projects=projects;this.clock=clock;
 }
 public DashboardDtos.Summary summary(UserPrincipal user){
  List<String> ids=guard.accessibleProjectIds(user);List<Pipeline> pipelines=pipelines(ids);
  long success=countRuns(ids,null,PipelineStatus.SUCCESS),failed=countRuns(ids,null,PipelineStatus.FAILED);
  long running=pipelines.stream().filter(p->runs.latest(p).status()==PipelineStatus.IN_PROGRESS).count();
  List<IncidentDtos.View> incidents=recentIncidents(ids);
  return new DashboardDtos.Summary(ids.size(),pipelines.size(),success,failed,running,countRuns(ids,null,PipelineStatus.QUEUED),
   openIncidents(ids,null),health(pipelines),recentRuns(ids),incidents,activityFor(ids,20));
 }
 public List<DashboardDtos.EnvironmentSummary> environments(UserPrincipal user){
  List<String> ids=guard.accessibleProjectIds(user);List<Pipeline> all=pipelines(ids);List<DashboardDtos.EnvironmentSummary> result=new ArrayList<>();
  for(Pipeline.Environment e:Pipeline.Environment.values()){
   List<Pipeline> selected=all.stream().filter(p->p.getEnvironment()==e).toList();
   result.add(new DashboardDtos.EnvironmentSummary(e,selected.stream().map(Pipeline::getProjectId).distinct().count(),selected.size(),
    countRuns(ids,e,PipelineStatus.SUCCESS),countRuns(ids,e,PipelineStatus.FAILED),
    selected.stream().filter(p->runs.latest(p).status()==PipelineStatus.IN_PROGRESS).count(),openIncidents(ids,e),health(selected)));
  }return result;
 }
 public DashboardDtos.ProjectSummary projectSummary(String id,UserPrincipal user){
  ProjectDtos.View view=projects.get(id,user);List<String> ids=List.of(id);
  return new DashboardDtos.ProjectSummary(view,health(pipelines(ids)),recentRuns(ids),recentIncidents(ids),activityFor(ids,20));
 }
 public List<DashboardDtos.FailureBucket> trend(UserPrincipal user,int days){
  if(days<1||days>90)throw new FlowSyncException(ErrorCode.INVALID_FILTER);
  LocalDate first=LocalDate.now(clock.withZone(ZoneOffset.UTC)).minusDays(days-1);
  var group=new Document("_id",new Document("$dateToString",new Document("format","%Y-%m-%d").append("date","$startedAt").append("timezone","UTC")))
   .append("success",new Document("$sum",new Document("$cond",List.of(new Document("$eq",List.of("$status","SUCCESS")),1,0))))
   .append("failed",new Document("$sum",new Document("$cond",List.of(new Document("$eq",List.of("$status","FAILED")),1,0))));
  List<Document> grouped=mongo.aggregate(Aggregation.newAggregation(Aggregation.match(Criteria.where("projectId").in(guard.accessibleProjectIds(user))
   .and("startedAt").gte(first.atStartOfDay(ZoneOffset.UTC).toInstant()).lt(first.plusDays(days).atStartOfDay(ZoneOffset.UTC).toInstant())
   .and("status").in(PipelineStatus.SUCCESS,PipelineStatus.FAILED)),context->new Document("$group",group)),PipelineRun.class,Document.class).getMappedResults();
  Map<String,Document> map=new HashMap<>();grouped.forEach(d->map.put(d.getString("_id"),d));
  List<DashboardDtos.FailureBucket> result=new ArrayList<>();
  for(int i=0;i<days;i++){LocalDate date=first.plusDays(i);Document d=map.get(date.toString());result.add(new DashboardDtos.FailureBucket(date,
   d==null?0:((Number)d.get("success")).longValue(),d==null?0:((Number)d.get("failed")).longValue()));}return result;
 }
 public List<DashboardDtos.Activity> activity(UserPrincipal user,int limit){
  if(limit<1||limit>100)throw new FlowSyncException(ErrorCode.INVALID_PAGINATION);return activityFor(guard.accessibleProjectIds(user),limit);
 }
 private List<DashboardDtos.Activity> activityFor(List<String> ids,int limit){
  List<DashboardDtos.Activity> result=new ArrayList<>();
  Query logQuery=Query.query(Criteria.where("projectId").in(ids)).with(Sort.by(Sort.Direction.DESC,"createdAt")).limit(limit);
  for(PipelineRunLog l:mongo.find(logQuery,PipelineRunLog.class))result.add(new DashboardDtos.Activity("RUN_STATE","Activity",l.getLogLevel().name().equals("ERROR")?"CRITICAL":"INFO",
   "Pipeline run "+Objects.toString(l.getStatus(),"updated"),l.getMessage(),l.getCreatedAt(),Map.of("pipelineId",l.getPipelineId(),"runId",l.getPipelineRunId())));
  for(Notification n:mongo.find(Query.query(Criteria.where("projectId").in(ids).and("type").in("PIPELINE_RECOVERED","INCIDENT_CREATED","INCIDENT_RESOLVED","LONG_RUNNING_DETECTED"))
   .with(Sort.by(Sort.Direction.DESC,"createdAt")).limit(limit),Notification.class))
   result.add(new DashboardDtos.Activity(n.getType(),"Bell",n.getSeverity().name(),n.getTitle(),n.getMessage(),n.getCreatedAt(),Map.of("pipelineId",n.getPipelineId(),"runId",n.getRunId())));
  List<String> pipelineIds=pipelines(ids).stream().map(Pipeline::getId).toList();
  for(WebhookEvent e:mongo.find(Query.query(Criteria.where("pipelineId").in(pipelineIds).and("httpStatus").gte(400)).with(Sort.by(Sort.Direction.DESC,"receivedAt")).limit(limit),WebhookEvent.class))
   result.add(new DashboardDtos.Activity("WEBHOOK_REJECTED","Webhook","WARNING","Webhook rejected",e.getFailureReason(),e.getReceivedAt(),Map.of("deliveryId",e.getId())));
  List<String> incidentIds=mongo.find(Query.query(Criteria.where("projectId").in(ids)),Incident.class).stream().map(Incident::getId).toList();
  for(AuditLog log:mongo.find(Query.query(Criteria.where("resourceType").is("INCIDENT").and("resourceId").in(incidentIds)
   .and("action").in(AuditLog.Action.INCIDENT_ACKNOWLEDGE,AuditLog.Action.INCIDENT_RESOLVE))
   .with(Sort.by(Sort.Direction.DESC,"createdAt")).limit(limit),AuditLog.class))
   result.add(new DashboardDtos.Activity(log.getAction().name(),"Flag","INFO","Incident updated",log.getAction().name(),log.getCreatedAt(),Map.of("incidentId",log.getResourceId())));
  return result.stream().sorted(Comparator.comparing(DashboardDtos.Activity::timestamp,Comparator.nullsLast(Comparator.reverseOrder()))).limit(limit).toList();
 }
 private List<Pipeline> pipelines(List<String> ids){return mongo.find(Query.query(Criteria.where("projectId").in(ids)),Pipeline.class);}
 private long countRuns(List<String> ids,Pipeline.Environment environment,PipelineStatus status){
  Query q=Query.query(Criteria.where("projectId").in(ids).and("status").is(status));if(environment!=null)q.addCriteria(Criteria.where("environment").is(environment));return mongo.count(q,PipelineRun.class);
 }
 private long openIncidents(List<String> ids,Pipeline.Environment environment){
  Query q=Query.query(Criteria.where("projectId").in(ids).and("state").in(Incident.State.OPEN,Incident.State.ACKNOWLEDGED));
  if(environment!=null)q.addCriteria(Criteria.where("environment").is(environment));return mongo.count(q,Incident.class);
 }
 private Double health(List<Pipeline> pipelines){
  var scores=pipelines.stream().map(p->analytics.internal(p.getId()).health().score()).filter(Objects::nonNull).mapToInt(Integer::intValue).average();
  return scores.isPresent()?Math.round(scores.getAsDouble()*10)/10.0:null;
 }
 private List<RunDtos.View> recentRuns(List<String> ids){return mongo.find(Query.query(Criteria.where("projectId").in(ids)).with(RunQueryService.newest()).limit(10),PipelineRun.class).stream().map(RunDtos.View::from).toList();}
 private List<IncidentDtos.View> recentIncidents(List<String> ids){return mongo.find(Query.query(Criteria.where("projectId").in(ids)).with(Sort.by(Sort.Direction.DESC,"updatedAt")).limit(10),Incident.class).stream().map(IncidentDtos.View::from).toList();}
}
