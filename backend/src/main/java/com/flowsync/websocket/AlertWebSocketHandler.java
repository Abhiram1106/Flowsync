package com.flowsync.websocket;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowsync.common.*;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.security.*;
import java.time.Clock;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
@Component
public class AlertWebSocketHandler extends TextWebSocketHandler{
 private final SessionRegistry sessions;private final ResourceAccessGuard guard;private final ObjectMapper mapper;private final Clock clock;private final FlowSyncProperties properties;
 public AlertWebSocketHandler(SessionRegistry sessions,ResourceAccessGuard guard,ObjectMapper mapper,Clock clock,FlowSyncProperties properties){
  this.sessions=sessions;this.guard=guard;this.mapper=mapper;this.clock=clock;this.properties=properties;
 }
 @Override public void afterConnectionEstablished(WebSocketSession session){sessions.register(session,(UserPrincipal)session.getAttributes().get("principal"));}
 @Override protected void handleTextMessage(WebSocketSession socket,TextMessage message){
  String id=socket.getId();
  if(message.asBytes().length>properties.getWebsocket().getMaximumFrameBytes()){sessions.close(id,1009,"Frame too large");return;}
  try{
   sessions.touch(id);UserPrincipal user=sessions.current(id);
   var command=mapper.readValue(message.getPayload(),SocketProtocol.Command.class);
   if(command==null)throw new FlowSyncException(ErrorCode.INVALID_REQUEST);
   command=command.normalized();
   if(command.action()==SocketProtocol.Action.PING){sessions.send(id,new SocketProtocol.Message("PONG",null,null,null,null,null,clock.instant()));return;}
   if(command.target()==null||command.id()==null)throw new FlowSyncException(ErrorCode.INVALID_REQUEST);
   if(command.action()==SocketProtocol.Action.SUBSCRIBE){
    try{if(command.target()==SocketProtocol.Target.PROJECT)guard.requireProjectAccess(command.id(),user);else guard.requirePipelineAccess(command.id(),user);}
    catch(FlowSyncException denied){throw new FlowSyncException(ErrorCode.SUBSCRIPTION_FORBIDDEN);}
    sessions.subscribe(id,command.target(),command.id());
   }else sessions.unsubscribe(id,command.target(),command.id());
   sessions.send(id,new SocketProtocol.Message(command.action()==SocketProtocol.Action.SUBSCRIBE?"SUBSCRIPTION_ACK":"UNSUBSCRIPTION_ACK",command.target(),command.id(),null,null,null,clock.instant()));
  }catch(FlowSyncException e){error(id,e.errorCode());}
  catch(java.io.IOException|IllegalArgumentException e){error(id,ErrorCode.INVALID_REQUEST);}
  catch(org.springframework.dao.DataAccessException e){sessions.close(id,1011,"Storage unavailable");}
 }
 private void error(String id,ErrorCode code){sessions.send(id,new SocketProtocol.Message("ERROR",null,null,code,code.message(),null,clock.instant()));}
 @Override public void afterConnectionClosed(WebSocketSession session,CloseStatus status){sessions.remove(session.getId());}
 @Override public void handleTransportError(WebSocketSession session,Throwable error){sessions.close(session.getId(),1011,"Transport failure");}
}
