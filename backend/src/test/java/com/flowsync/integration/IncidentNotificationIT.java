package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import static org.junit.jupiter.api.Assertions.*;
class IncidentNotificationIT extends IntegrationTestSupport{
 @Test void opensAcknowledgesNotesAndAutoResolvesWithRecoveryNotification(){
  Created p=pipeline(admin);for(int i=0;i<3;i++)completed(p,20+i,false,Instant.now().minusSeconds((5-i)*3600));
  var incident=data(get("/api/incidents?state=OPEN",admin)).path("content").get(0);String id=incident.path("id").asText();assertEquals(3,incident.path("failureCount").asInt());
  assertEquals("ACKNOWLEDGED",data(post("/api/incidents/"+id+"/acknowledge",null,admin)).path("state").asText());
  assertEquals(1,data(post("/api/incidents/"+id+"/notes",Map.of("body","Investigating the failing step"),admin)).path("notes").size());
  completed(p,23,true,Instant.now().minusSeconds(3600));
  var resolved=data(get("/api/incidents/"+id,admin));assertEquals("RESOLVED",resolved.path("state").asText());assertTrue(resolved.path("resolvedAutomatically").asBoolean());
  assertEquals(409,post("/api/incidents/"+id+"/acknowledge",null,admin).getStatusCode().value());
  assertEquals(1,data(get("/api/notifications?type=PIPELINE_RECOVERED",admin)).path("totalElements").asInt());
  var notes=data(get("/api/notifications",admin)).path("content");String notificationId=notes.get(0).path("id").asText();
  long unread=data(get("/api/notifications/unread-count",admin)).path("count").asLong();
  assertEquals(200,request(HttpMethod.PATCH,"/api/notifications/"+notificationId+"/read",null,admin,new HttpHeaders()).getStatusCode().value());
  assertEquals(unread-1,data(get("/api/notifications/unread-count",admin)).path("count").asLong());
 }
}
