package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.*;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import static org.junit.jupiter.api.Assertions.*;
class WebSocketIT extends IntegrationTestSupport{
 @Test void ticketSubscribeAndRealWebhookAlert()throws Exception{
  Created p=pipeline(admin);String ticket=data(post("/api/ws/ticket",null,admin)).path("ticket").asText();
  BlockingQueue<String> messages=new LinkedBlockingQueue<>();StandardWebSocketClient client=new StandardWebSocketClient();
  WebSocketHttpHeaders headers=new WebSocketHttpHeaders();headers.setOrigin("https://localhost:5173");
  URI uri=URI.create("ws://localhost:"+port+"/ws/alerts?ticket="+ticket);
  WebSocketSession session=client.execute(new TextWebSocketHandler(){
   @Override protected void handleTextMessage(WebSocketSession socket,TextMessage text){messages.add(text.getPayload());}
  },headers,uri).get(10,TimeUnit.SECONDS);
  try{
   session.sendMessage(new TextMessage(mapper.writeValueAsString(Map.of("action","SUBSCRIBE","target","PIPELINE","id",p.id()))));
   assertEquals("SUBSCRIPTION_ACK",mapper.readTree(messages.poll(10,TimeUnit.SECONDS)).path("type").asText());
   completed(p,500,true,Instant.now().minusSeconds(120));
   var alert=mapper.readTree(messages.poll(10,TimeUnit.SECONDS));assertEquals("ALERT",alert.path("type").asText());assertEquals(p.id(),alert.path("data").path("pipelineId").asText());
   assertThrows(Exception.class,()->client.execute(new TextWebSocketHandler(),headers,uri).get(10,TimeUnit.SECONDS));
  }finally{session.close();}
 }
 @Test void unauthorizedSubscriptionIsRejected()throws Exception{
  Created p=pipeline(admin);String user=data(register("socket-user@example.invalid")).path("accessToken").asText();
  String ticket=data(post("/api/ws/ticket",null,user)).path("ticket").asText();BlockingQueue<String> messages=new LinkedBlockingQueue<>();
  WebSocketHttpHeaders headers=new WebSocketHttpHeaders();headers.setOrigin("https://localhost:5173");
  WebSocketSession session=new StandardWebSocketClient().execute(new TextWebSocketHandler(){
   @Override protected void handleTextMessage(WebSocketSession socket,TextMessage text){messages.add(text.getPayload());}
  },headers,URI.create("ws://localhost:"+port+"/ws/alerts?ticket="+ticket)).get(10,TimeUnit.SECONDS);
  try{
   session.sendMessage(new TextMessage(mapper.writeValueAsString(Map.of("action","SUBSCRIBE","target","PROJECT","id",p.projectId()))));
   assertEquals("SUBSCRIPTION_FORBIDDEN",mapper.readTree(messages.poll(10,TimeUnit.SECONDS)).path("errorCode").asText());
  }finally{session.close();}
 }
}
