package com.flowsync.websocket;
import com.flowsync.auth.*;
import com.flowsync.common.*;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.security.UserPrincipal;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.http.server.*;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;
@Component
public class TicketHandshakeInterceptor implements HandshakeInterceptor{
 private final TicketService tickets;private final UserRepository users;private final RefreshSessionService sessions;private final FlowSyncProperties properties;
 public TicketHandshakeInterceptor(TicketService tickets,UserRepository users,RefreshSessionService sessions,FlowSyncProperties properties){
  this.tickets=tickets;this.users=users;this.sessions=sessions;this.properties=properties;
 }
 @Override public boolean beforeHandshake(ServerHttpRequest request,ServerHttpResponse response,WebSocketHandler handler,Map<String,Object> attributes){
  try{
   String origin=request.getHeaders().getOrigin();
   if(origin==null||!properties.getSecurity().getAllowedOrigins().contains(origin)){response.setStatusCode(HttpStatus.FORBIDDEN);return false;}
   var params=UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams();
   if(params.size()!=1||params.get("ticket")==null||params.get("ticket").size()!=1)throw new FlowSyncException(ErrorCode.WS_TICKET_INVALID);
   UserPrincipal issued=tickets.consume(params.getFirst("ticket"));
   User current=users.findForAuthenticationById(issued.getId()).orElseThrow(()->new FlowSyncException(ErrorCode.WS_TICKET_INVALID));
   if(!sessions.isActive(current,issued.getSessionId()))throw new FlowSyncException(ErrorCode.WS_TICKET_INVALID);
   attributes.put("principal",RefreshSessionService.principal(current,issued.getSessionId()));return true;
  }catch(FlowSyncException|IllegalArgumentException e){response.setStatusCode(HttpStatus.UNAUTHORIZED);return false;}
  catch(org.springframework.dao.DataAccessException e){response.setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);return false;}
 }
 @Override public void afterHandshake(ServerHttpRequest request,ServerHttpResponse response,WebSocketHandler handler,Exception exception){}
}
