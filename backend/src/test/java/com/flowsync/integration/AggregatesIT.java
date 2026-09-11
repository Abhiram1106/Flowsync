package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AggregatesIT extends IntegrationTestSupport{
 @Test void countersTrendSearchAndEnvironmentsComeFromOwnedRecords(){
  Created p=pipeline(admin);completed(p,9,true,Instant.now().minusSeconds(3600));completed(p,10,false,Instant.now().minusSeconds(1800));
  var summary=data(get("/api/dashboard/summary",admin));assertEquals(1,summary.path("totalProjects").asInt());assertEquals(1,summary.path("successfulRuns").asInt());assertEquals(1,summary.path("failedRuns").asInt());
  assertTrue(summary.path("healthScore").isNull());assertFalse(summary.path("recentActivity").isEmpty());
  var trend=data(get("/api/dashboard/failure-trend?days=14",admin));assertEquals(14,trend.size());
  assertEquals(3,data(get("/api/environments",admin)).size());
  assertEquals(1,data(get("/api/search?q=Test%20CI",admin)).path("pipelines").size());
  String user=data(register("search-user@example.invalid")).path("accessToken").asText();
  assertEquals(0,data(get("/api/search?q=Test",user)).path("pipelines").size());
 }
}
