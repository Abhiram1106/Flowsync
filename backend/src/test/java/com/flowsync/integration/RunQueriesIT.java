package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RunQueriesIT extends IntegrationTestSupport{
 @Test void historyFiltersPaginationLatestAndLogs(){
  Created p=pipeline(admin);for(int i=0;i<5;i++)completed(p,100+i,i%2==0,Instant.now().minusSeconds((6-i)*3600));
  var first=data(get("/api/pipelines/"+p.id()+"/runs?page=0&size=2",admin));assertEquals(5,first.path("totalElements").asInt());assertTrue(first.path("hasNext").asBoolean());
  var filtered=data(get("/api/runs?status=FAILED&environment=prod&pipelineId="+p.id(),admin));assertEquals(2,filtered.path("totalElements").asInt());
  assertEquals(400,get("/api/runs?size=101",admin).getStatusCode().value());
  var latest=data(get("/api/pipelines/"+p.id()+"/latest-status",admin));assertEquals(60,latest.path("durationSeconds").asInt());
  assertFalse(data(get("/api/runs/"+latest.path("runId").asText()+"/logs",admin)).path("content").isEmpty());
 }
}
