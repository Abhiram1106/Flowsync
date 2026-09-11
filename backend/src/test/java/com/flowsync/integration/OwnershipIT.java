package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class OwnershipIT extends IntegrationTestSupport{
 @Test void otherUserCannotSeeProjectPipelineRunIncidentOrLogs(){
  String owner=data(register("owner@example.invalid")).path("accessToken").asText();
  String stranger=data(register("stranger@example.invalid")).path("accessToken").asText();Created p=pipeline(owner);
  String last=null;for(int i=0;i<3;i++)last=completed(p,200+i,false,Instant.now().minusSeconds((4-i)*3600));
  assertEquals(404,get("/api/projects/"+p.projectId(),stranger).getStatusCode().value());
  assertEquals(404,get("/api/pipelines/"+p.id(),stranger).getStatusCode().value());
  assertEquals(404,get("/api/pipelines/"+p.id()+"/runs/"+last,stranger).getStatusCode().value());
  assertEquals(404,get("/api/runs/"+last+"/logs",stranger).getStatusCode().value());
  String incident=data(get("/api/incidents",owner)).path("content").get(0).path("id").asText();
  assertEquals(404,get("/api/incidents/"+incident,stranger).getStatusCode().value());
  assertEquals(0,data(get("/api/projects",stranger)).path("totalElements").asInt());
 }
}
