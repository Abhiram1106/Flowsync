package com.flowsync.unit;
import com.flowsync.websocket.TicketService;
import com.flowsync.security.CryptoService;
import com.flowsync.common.FlowSyncException;
import com.flowsync.support.TestFixtures;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class TicketServiceTest{
 @Test void consumesOnceAndExpires(){
  Clock clock=mock(Clock.class);Instant now=Instant.parse("2026-05-27T12:00:00Z");when(clock.instant()).thenReturn(now);
  var p=TestFixtures.properties();var crypto=new CryptoService(p);var user=TestFixtures.principal(crypto);var service=new TicketService(crypto,clock,p);
  var first=service.issue(user);assertSame(user,service.consume(first.ticket()));assertThrows(FlowSyncException.class,()->service.consume(first.ticket()));
  var expired=service.issue(user);when(clock.instant()).thenReturn(now.plusSeconds(61));assertThrows(FlowSyncException.class,()->service.consume(expired.ticket()));
 }
}
