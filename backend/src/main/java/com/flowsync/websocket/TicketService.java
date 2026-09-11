package com.flowsync.websocket;
import com.flowsync.common.*;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.security.*;
import java.time.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
@Service
public class TicketService{
 private final ConcurrentHashMap<String,Entry> tickets=new ConcurrentHashMap<>();
 private final CryptoService crypto;private final Clock clock;private final FlowSyncProperties properties;
 public TicketService(CryptoService crypto,Clock clock,FlowSyncProperties properties){this.crypto=crypto;this.clock=clock;this.properties=properties;}
 public synchronized Issued issue(UserPrincipal user){
  sweep();if(tickets.size()>=properties.getWebsocket().getMaximumTickets())throw new FlowSyncException(ErrorCode.SERVICE_UNAVAILABLE);
  String ticket=crypto.randomToken();int ttl=properties.getWebsocket().getTicketTtlSeconds();
  tickets.put(ticket,new Entry(user,clock.instant().plusSeconds(ttl)));return new Issued(ticket,ttl);
 }
 public UserPrincipal consume(String ticket){
  if(ticket==null||!ticket.matches("[A-Za-z0-9_-]{43}"))throw new FlowSyncException(ErrorCode.WS_TICKET_INVALID);
  Entry entry=tickets.remove(ticket);
  if(entry==null||!entry.expiresAt().isAfter(clock.instant()))throw new FlowSyncException(ErrorCode.WS_TICKET_INVALID);
  return entry.user();
 }
 @Scheduled(fixedDelay=15000)public void sweep(){Instant now=clock.instant();tickets.entrySet().removeIf(e->!e.getValue().expiresAt().isAfter(now));}
 private record Entry(UserPrincipal user,Instant expiresAt){}
 public record Issued(String ticket,int expiresInSeconds){@Override public String toString(){return "Issued[redacted]";}}
}
