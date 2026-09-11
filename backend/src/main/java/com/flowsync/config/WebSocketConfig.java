package com.flowsync.config;
import com.flowsync.websocket.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;
@Configuration(proxyBeanMethods=false) @EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer{
 private final AlertWebSocketHandler handler;private final TicketHandshakeInterceptor tickets;private final FlowSyncProperties properties;
 public WebSocketConfig(AlertWebSocketHandler handler,TicketHandshakeInterceptor tickets,FlowSyncProperties properties){this.handler=handler;this.tickets=tickets;this.properties=properties;}
 @Override public void registerWebSocketHandlers(WebSocketHandlerRegistry registry){
  registry.addHandler(handler,"/ws/alerts").addInterceptors(tickets).setAllowedOrigins(properties.getSecurity().getAllowedOrigins().toArray(String[]::new));
 }
}
