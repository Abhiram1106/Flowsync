package com.flowsync.websocket;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowsync.auth.*;
import com.flowsync.common.*;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.security.*;
import java.io.IOException;
import java.time.Clock;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
@Component
public class SessionRegistry{
 private final ConcurrentHashMap<String,Meta> sessions=new ConcurrentHashMap<>();
 private final ConcurrentHashMap<String,Set<String>> projects=new ConcurrentHashMap<>(),pipelines=new ConcurrentHashMap<>();
 private final ObjectMapper mapper;private final Clock clock;private final FlowSyncProperties properties;
 private final UserRepository users;private final RefreshSessionService refresh;
 public SessionRegistry(ObjectMapper mapper,Clock clock,FlowSyncProperties properties,UserRepository users,RefreshSessionService refresh){
  this.mapper=mapper;this.clock=clock;this.properties=properties;this.users=users;this.refresh=refresh;
 }
 public synchronized void register(WebSocketSession session,UserPrincipal user){
  List<Meta> existing=sessions.values().stream().filter(s->s.user.getId().equals(user.getId())).sorted(Comparator.comparingLong(s->s.openedAt)).toList();
  if(existing.size()>=properties.getWebsocket().getMaximumSessionsPerUser())close(existing.getFirst().socket.getId(),1008,"Session limit");
  session.setTextMessageSizeLimit(properties.getWebsocket().getMaximumFrameBytes());
  sessions.put(session.getId(),new Meta(new ConcurrentWebSocketSessionDecorator(session,5000,65536),user,clock.millis()));
 }
 public Meta require(String id){Meta meta=sessions.get(id);if(meta==null)throw new FlowSyncException(ErrorCode.WS_TICKET_INVALID);return meta;}
 public UserPrincipal current(String id){
  Meta meta=require(id);User user=users.findForAuthenticationById(meta.user.getId()).orElse(null);
  if(user==null||!refresh.isActive(user,meta.user.getSessionId())){close(id,1008,"Session expired");throw new FlowSyncException(ErrorCode.WS_TICKET_INVALID);}
  meta.user=RefreshSessionService.principal(user,meta.user.getSessionId());return meta.user;
 }
 public void touch(String id){require(id).lastFrameAt=clock.millis();}
 public synchronized void subscribe(String sessionId,SocketProtocol.Target target,String resourceId){
  Meta meta=require(sessionId);String key=target+":"+resourceId;
  if(meta.subscriptions.contains(key))return;
  if(meta.subscriptions.size()>=properties.getWebsocket().getMaximumSubscriptions())throw new FlowSyncException(ErrorCode.SUBSCRIPTION_LIMIT_EXCEEDED);
  meta.subscriptions.add(key);index(target).computeIfAbsent(resourceId,k->ConcurrentHashMap.newKeySet()).add(sessionId);
 }
 public synchronized void unsubscribe(String sessionId,SocketProtocol.Target target,String resourceId){
  Meta meta=sessions.get(sessionId);if(meta!=null)meta.subscriptions.remove(target+":"+resourceId);
  index(target).computeIfPresent(resourceId,(key,ids)->{ids.remove(sessionId);return ids.isEmpty()?null:ids;});
 }
 public Set<String> recipients(String projectId,String pipelineId){
  Set<String> ids=new HashSet<>(projects.getOrDefault(projectId,Set.of()));ids.addAll(pipelines.getOrDefault(pipelineId,Set.of()));return ids;
 }
 public void send(String id,SocketProtocol.Message message){
  Meta meta=sessions.get(id);if(meta==null)return;
  try{if(meta.socket.isOpen())meta.socket.sendMessage(new TextMessage(mapper.writeValueAsString(message)));else remove(id);}
  catch(IOException|RuntimeException e){close(id,1011,"Transport failure");}
 }
 public synchronized void remove(String id){
  Meta meta=sessions.remove(id);if(meta==null)return;
  for(String subscription:List.copyOf(meta.subscriptions)){
   int separator=subscription.indexOf(':');unsubscribe(id,SocketProtocol.Target.valueOf(subscription.substring(0,separator)),subscription.substring(separator+1));
  }meta.subscriptions.clear();
 }
 public void close(String id,int code,String reason){
  Meta meta=sessions.get(id);remove(id);if(meta!=null)try{meta.socket.close(new CloseStatus(code,reason));}catch(IOException ignored){}
 }
 @Scheduled(fixedDelay=15000)public void sweep(){
  long oldest=clock.millis()-properties.getWebsocket().getIdleTimeoutSeconds()*1000L;
  sessions.forEach((id,meta)->{if(meta.lastFrameAt<oldest)close(id,1001,"Idle timeout");});
 }
 @EventListener public void revoked(RefreshSessionService.SessionRevoked event){
  sessions.forEach((id,meta)->{if(meta.user.getId().equals(event.userId())&&meta.user.getSessionId().equals(event.familyId()))close(id,1008,"Session revoked");});
 }
 @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT,fallbackExecution=true)
 public void deleted(ResourceDeletionService.ResourceDeleted event){
  var target=SocketProtocol.Target.valueOf(event.target());Set<String> ids=Set.copyOf(index(target).getOrDefault(event.id(),Set.of()));
  ids.forEach(id->unsubscribe(id,target,event.id()));
 }
 public void closeUser(String userId){sessions.forEach((id,m)->{if(m.user.getId().equals(userId))close(id,1008,"Account changed");});}
 public int activeSessions(){return sessions.size();}
 public long totalSubscriptions(){return sessions.values().stream().mapToLong(m->m.subscriptions.size()).sum();}
 private ConcurrentHashMap<String,Set<String>> index(SocketProtocol.Target target){return target==SocketProtocol.Target.PROJECT?projects:pipelines;}
 public static final class Meta{
  private final WebSocketSession socket;private volatile UserPrincipal user;private final long openedAt;private volatile long lastFrameAt;
  private final Set<String> subscriptions=ConcurrentHashMap.newKeySet();
  private Meta(WebSocketSession socket,UserPrincipal user,long now){this.socket=socket;this.user=user;this.openedAt=now;this.lastFrameAt=now;}
 }
}
