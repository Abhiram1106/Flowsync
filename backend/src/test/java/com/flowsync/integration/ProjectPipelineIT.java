package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import static org.junit.jupiter.api.Assertions.*;
class ProjectPipelineIT extends IntegrationTestSupport{
 @Test void secretsAreOneTimeAndCascadeDeletesPersistedChildren(){
  Created p=pipeline(admin);String secret=p.secret();assertFalse(secret.isBlank());assertFalse(p.token().isBlank());
  var detail=get("/api/pipelines/"+p.id(),admin);assertFalse(detail.getBody().toString().contains(secret));assertFalse(detail.getBody().toString().contains("webhookSecretEncrypted"));
  var rotated=data(post("/api/pipelines/"+p.id()+"/rotate-secret",null,admin));assertNotEquals(secret,rotated.path("webhookSecret").asText());
  Created next=new Created(p.id(),p.projectId(),rotated.path("webhookSecret").asText(),rotated.path("ingestToken").asText(),p.repository());
  completed(next,42,true,Instant.now().minusSeconds(120));
  assertEquals(401,webhook(p,github(p,43,"completed","success",Instant.now()),"old-secret").getStatusCode().value());
  assertEquals(200,request(HttpMethod.PUT,"/api/projects/"+p.projectId(),Map.of("name","Renamed","description","Updated"),admin,new HttpHeaders()).getStatusCode().value());
  assertEquals(200,request(HttpMethod.DELETE,"/api/projects/"+p.projectId(),null,admin,new HttpHeaders()).getStatusCode().value());
  assertEquals(0,mongo.getCollection("pipeline_runs").countDocuments());assertEquals(0,mongo.getCollection("pipeline_run_logs").countDocuments());assertEquals(0,mongo.getCollection("pipelines").countDocuments());
 }
 @Test void ownerScopedSlugAllocatesSuffix(){
  String one=data(post("/api/projects",Map.of("name","Same"),admin)).path("slug").asText();
  String two=data(post("/api/projects",Map.of("name","Same"),admin)).path("slug").asText();
  assertEquals("same",one);assertEquals("same-2",two);
 }
}
