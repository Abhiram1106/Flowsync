package com.flowsync.alert;
import com.flowsync.common.FlowSyncException;
import com.flowsync.security.ResourceAccessGuard;
import com.flowsync.websocket.*;
import java.time.Clock;
import org.springframework.stereotype.Component;
@Component
public class AlertBroadcaster{
 private final SessionRegistry sessions;private final ResourceAccessGuard guard;private final Clock clock;
 public AlertBroadcaster(SessionRegistry sessions,ResourceAccessGuard guard,Clock clock){this.sessions=sessions;this.guard=guard;this.clock=clock;}
 public void broadcast(AlertPayload alert){
  for(String id:sessions.recipients(alert.projectId(),alert.pipelineId())){
   try{guard.requirePipelineAccess(alert.pipelineId(),sessions.current(id));
    sessions.send(id,new SocketProtocol.Message("ALERT",null,null,null,null,alert,clock.instant()));
   }catch(FlowSyncException e){sessions.close(id,1008,"Access changed");}
  }
 }
}
