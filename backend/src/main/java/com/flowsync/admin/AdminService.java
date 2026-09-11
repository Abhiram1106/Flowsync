package com.flowsync.admin;
import com.flowsync.audit.*;
import com.flowsync.auth.*;
import com.flowsync.common.*;
import com.flowsync.config.IngestionMetrics;
import com.flowsync.security.*;
import com.flowsync.websocket.SessionRegistry;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AdminService{
 private final MongoTemplate mongo;private final UserRepository users;private final AuditService audit;
 private final SessionRegistry sockets;private final IngestionMetrics metrics;private final String version;
 public AdminService(MongoTemplate mongo,UserRepository users,AuditService audit,SessionRegistry sockets,IngestionMetrics metrics,@Value("$"+"{info.app.version}")String version){
  this.mongo=mongo;this.users=users;this.audit=audit;this.sockets=sockets;this.metrics=metrics;this.version=version;
 }
 public PagedResponse<AuthDtos.UserProfile> users(int page,int size){
  return PagedResponse.query(mongo,new Query(),QueryOptions.page(page,size,null,Set.of("createdAt"),"createdAt"),User.class,AuthDtos.UserProfile::from);
 }
 @Transactional public AuthDtos.UserProfile role(String id,Role role,UserPrincipal actor,HttpServletRequest request){
  lockBootstrap();User target=target(id);
  if(actor.getId().equals(id)&&role!=Role.ADMIN)throw new FlowSyncException(ErrorCode.SELF_ADMIN_CHANGE_FORBIDDEN);
  if(target.getRole()==Role.ADMIN&&target.isEnabled()&&role!=Role.ADMIN&&users.countByRoleAndEnabled(Role.ADMIN,true)<=1)throw new FlowSyncException(ErrorCode.LAST_ADMIN_REQUIRED);
  Role previous=target.getRole();target.setRole(role);if(previous!=role)target.getRefreshSessions().clear();users.save(target);
  audit.record(actor,AuditLog.Action.USER_ROLE_CHANGE,"USER",id,Map.of("previousRole",previous.name(),"newRole",role.name()),AuditLog.Outcome.SUCCESS,request);
  if(previous!=role)sockets.closeUser(id);return AuthDtos.UserProfile.from(target);
 }
 @Transactional public AuthDtos.UserProfile status(String id,boolean enabled,UserPrincipal actor,HttpServletRequest request){
  lockBootstrap();User target=target(id);
  if(actor.getId().equals(id)&&!enabled)throw new FlowSyncException(ErrorCode.SELF_ADMIN_CHANGE_FORBIDDEN);
  if(!enabled&&target.isEnabled()&&target.getRole()==Role.ADMIN&&users.countByRoleAndEnabled(Role.ADMIN,true)<=1)throw new FlowSyncException(ErrorCode.LAST_ADMIN_REQUIRED);
  target.setEnabled(enabled);if(!enabled)target.getRefreshSessions().clear();users.save(target);
  audit.record(actor,AuditLog.Action.USER_STATUS_CHANGE,"USER",id,Map.of("enabled",enabled),AuditLog.Outcome.SUCCESS,request);
  if(!enabled)sockets.closeUser(id);return AuthDtos.UserProfile.from(target);
 }
 public AdminDtos.SystemHealth health(){
  long start=System.nanoTime();boolean up;
  try{mongo.executeCommand(new Document("ping",1));up=true;}catch(org.springframework.dao.DataAccessException e){up=false;}
  return new AdminDtos.SystemHealth(up?"UP":"DEGRADED",up?"UP":"DOWN",(System.nanoTime()-start)/1000000.0,sockets.activeSessions(),
   sockets.totalSubscriptions(),metrics.snapshot(),java.lang.management.ManagementFactory.getRuntimeMXBean().getUptime()/1000,version);
 }
 private void lockBootstrap(){
  User bootstrap=mongo.findOne(Query.query(Criteria.where("bootstrapAdmin").is(true)),User.class);
  if(bootstrap==null)throw new FlowSyncException(ErrorCode.SERVICE_UNAVAILABLE);
  mongo.save(bootstrap);
 }
 private User target(String id){if(!ObjectId.isValid(id))throw new FlowSyncException(ErrorCode.USER_NOT_FOUND);return users.findById(id).orElseThrow(()->new FlowSyncException(ErrorCode.USER_NOT_FOUND));}
}
