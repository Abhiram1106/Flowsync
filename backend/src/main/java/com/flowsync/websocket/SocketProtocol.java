package com.flowsync.websocket;
import com.flowsync.alert.AlertPayload;
import com.flowsync.common.ErrorCode;
import java.time.Instant;
public final class SocketProtocol{
 private SocketProtocol(){}
 public enum Action{SUBSCRIBE,UNSUBSCRIBE,PING}
 public enum Target{PROJECT,PIPELINE}
 public record Command(Action action,Target target,String id,String subscribe,String projectId,String pipelineId){
  public Command normalized(){
   if(action!=null)return this;
   if("project".equals(subscribe))return new Command(Action.SUBSCRIBE,Target.PROJECT,projectId,null,null,null);
   if("pipeline".equals(subscribe))return new Command(Action.SUBSCRIBE,Target.PIPELINE,pipelineId,null,null,null);
   throw new com.flowsync.common.FlowSyncException(ErrorCode.INVALID_REQUEST);
  }
 }
 public record Message(String type,Target target,String id,ErrorCode errorCode,String message,AlertPayload data,Instant sentAt){}
}
