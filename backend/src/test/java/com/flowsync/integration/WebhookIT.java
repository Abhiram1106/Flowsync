package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import static org.junit.jupiter.api.Assertions.*;
class WebhookIT extends IntegrationTestSupport{
 @Test void duplicateDeliveryAndStateSequenceKeepOneRun(){
  Created p=pipeline(admin);Instant time=Instant.now().minusSeconds(120);
  byte[] queued=github(p,123,"queued",null,time);
  assertEquals(200,webhook(p,queued,"delivery-queued").getStatusCode().value());
  assertTrue(data(webhook(p,queued,"delivery-queued")).path("duplicate").asBoolean());
  assertEquals(200,webhook(p,github(p,123,"in_progress",null,time),"delivery-started").getStatusCode().value());
  var complete=webhook(p,github(p,123,"completed","success",time),"delivery-completed");
  String id=data(complete).path("runId").asText();settle(id);
  assertEquals(1,mongo.getCollection("pipeline_runs").countDocuments());
  assertEquals("SUCCESS",data(get("/api/pipelines/"+p.id()+"/latest-status",admin)).path("status").asText());
  assertEquals(200,webhook(p,queued,"late-queued").getStatusCode().value());
  assertEquals("SUCCESS",data(get("/api/pipelines/"+p.id()+"/latest-status",admin)).path("status").asText());
 }
 @Test void badSignatureAuditedWithoutPoisoningDeliveryIdentity(){
  Created p=pipeline(admin);byte[] body=github(p,99,"completed","failure",Instant.now().minusSeconds(120));HttpHeaders headers=new HttpHeaders();
  headers.set("X-GitHub-Event","workflow_run");headers.set("X-GitHub-Delivery","reuse-after-invalid");headers.set("X-Hub-Signature-256","sha256"+"="+"0".repeat(64));
  assertEquals(401,request(HttpMethod.POST,"/api/webhooks/github/actions",body,null,headers).getStatusCode().value());
  assertEquals(0,mongo.getCollection("pipeline_runs").countDocuments());
  assertEquals(1,mongo.getCollection("webhook_events").countDocuments(new org.bson.Document("signatureValid",false)));
  assertEquals(200,webhook(p,body,"reuse-after-invalid").getStatusCode().value());
 }
 @Test void fallbackIngestUsesRealTokenAndDedupe(){
  Created p=pipeline(admin);HttpHeaders headers=new HttpHeaders();headers.set("X-FlowSync-Token",p.token());
  Map<String,Object> body=Map.of("deliveryId","compact-1","repositoryOwner","test-owner","repositoryName",p.repository(),"workflowName","ci.yml","externalRunId","fallback-1","status","success");
  assertEquals(200,request(HttpMethod.POST,"/api/webhooks/ingest",body,null,headers).getStatusCode().value());
  assertTrue(data(request(HttpMethod.POST,"/api/webhooks/ingest",body,null,headers)).path("duplicate").asBoolean());
  assertEquals(1,mongo.getCollection("pipeline_runs").countDocuments());
 }
}
