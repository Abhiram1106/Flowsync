package com.flowsync.notification;
import com.flowsync.alert.AlertPayload;
import com.flowsync.common.*;
import com.flowsync.project.Project;
import com.flowsync.security.UserPrincipal;
import java.time.Clock;
import java.util.Set;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
@Service
public class NotificationService{
 private final MongoTemplate mongo;private final NotificationRepository repository;private final Clock clock;
 private final com.flowsync.security.ResourceAccessGuard guard;
 public NotificationService(MongoTemplate mongo,NotificationRepository repository,Clock clock,com.flowsync.security.ResourceAccessGuard guard){this.mongo=mongo;this.repository=repository;this.clock=clock;this.guard=guard;}
 public void create(AlertPayload alert,String key,String incidentId){
  Project project=mongo.findById(alert.projectId(),Project.class);if(project==null)return;
  if(repository.existsByUserIdAndEffectKey(project.getOwnerId(),key))return;
  Notification n=new Notification();n.setUserId(project.getOwnerId());n.setType(alert.eventType());n.setSeverity(Notification.Severity.valueOf(alert.severity()));
  n.setTitle(alert.pipelineName());n.setMessage(alert.message());n.setProjectId(alert.projectId());n.setPipelineId(alert.pipelineId());n.setRunId(alert.runId());
  n.setIncidentId(incidentId);n.setEffectKey(key);n.setAlert(alert);repository.insert(n);
 }
 public PagedResponse<NotificationDtos.View> list(UserPrincipal user,int page,int size,Boolean read,String type,Notification.Severity severity){
  Query q=Query.query(guard.notificationScope(user));if(read!=null)q.addCriteria(Criteria.where("read").is(read));
  if(type!=null)q.addCriteria(Criteria.where("type").is(QueryOptions.search(type)));if(severity!=null)q.addCriteria(Criteria.where("severity").is(severity));
  return PagedResponse.query(mongo,q,QueryOptions.page(page,size,null,Set.of("createdAt"),"createdAt"),Notification.class,NotificationDtos.View::from);
 }
 public long unread(UserPrincipal user){return mongo.count(Query.query(guard.notificationScope(user).and("read").is(false)),Notification.class);}
 public NotificationDtos.View read(String id,UserPrincipal user){
  guard.requireNotificationAccess(id,user);
  Notification n=mongo.findAndModify(Query.query(guard.notificationScope(user).and("id").is(id)),
   new Update().set("read",true).set("readAt",clock.instant()).set("updatedAt",clock.instant()),
   org.springframework.data.mongodb.core.FindAndModifyOptions.options().returnNew(true),Notification.class);
  if(n==null)throw new FlowSyncException(ErrorCode.NOTIFICATION_NOT_FOUND);return NotificationDtos.View.from(n);
 }
 public void readAll(UserPrincipal user){mongo.updateMulti(Query.query(guard.notificationScope(user).and("read").is(false)),
  new Update().set("read",true).set("readAt",clock.instant()).set("updatedAt",clock.instant()),Notification.class);}
}
