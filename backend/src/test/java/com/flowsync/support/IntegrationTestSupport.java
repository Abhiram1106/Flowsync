package com.flowsync.support;
import com.fasterxml.jackson.databind.*;
import com.flowsync.run.RunEffectsDispatcher;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.function.BooleanSupplier;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.*;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.*;
import org.testcontainers.utility.DockerImageName;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
@DirtiesContext(classMode=DirtiesContext.ClassMode.AFTER_CLASS)
public abstract class IntegrationTestSupport{
 @Container protected static final MongoDBContainer MONGO=new MongoDBContainer(DockerImageName.parse("mongo:7.0.21"));
 private static final String JWT_KEY=TestFixtures.key(),ENCRYPTION_KEY=TestFixtures.key();
 protected static final String PASSWORD="Integration-test-password-42";
 @DynamicPropertySource static void properties(DynamicPropertyRegistry registry){
  registry.add("spring.data.mongodb.uri",MONGO::getReplicaSetUrl);
  registry.add("flowsync.auth.jwt-secret",()->JWT_KEY);registry.add("flowsync.webhook.encryption-key",()->ENCRYPTION_KEY);
 }
 @Autowired protected TestRestTemplate http;@Autowired protected ObjectMapper mapper;
 @Autowired protected MongoTemplate mongo;@Autowired protected RunEffectsDispatcher effects;
 @LocalServerPort protected int port;
 protected String admin;
 @BeforeEach void reset(){
  for(String name:List.of("notifications","incidents","pipeline_run_logs","pipeline_runs","pipelines","projects","webhook_events","audit_logs","users"))mongo.getCollection(name).deleteMany(new Document());
  admin=register("admin-"+UUID.randomUUID()+"@example.invalid").getBody().path("data").path("accessToken").asText();
 }
 protected ResponseEntity<JsonNode> register(String email){return request(HttpMethod.POST,"/api/auth/register",Map.of("name","Integration Account","email",email,"password",PASSWORD),null,new HttpHeaders());}
 protected ResponseEntity<JsonNode> request(HttpMethod method,String path,Object body,String token,HttpHeaders headers){
  headers.setContentType(MediaType.APPLICATION_JSON);headers.setOrigin("https://localhost:5173");if(token!=null)headers.setBearerAuth(token);
  return http.exchange(path,method,new HttpEntity<>(body,headers),JsonNode.class);
 }
 protected ResponseEntity<JsonNode> get(String path,String token){return request(HttpMethod.GET,path,null,token,new HttpHeaders());}
 protected ResponseEntity<JsonNode> post(String path,Object body,String token){return request(HttpMethod.POST,path,body,token,new HttpHeaders());}
 protected JsonNode data(ResponseEntity<JsonNode> response){org.junit.jupiter.api.Assertions.assertTrue(response.getStatusCode().is2xxSuccessful(),()->String.valueOf(response.getBody()));return Objects.requireNonNull(response.getBody()).path("data");}
 protected Created pipeline(String token){
  String project=data(post("/api/projects",Map.of("name","Test Project","description","Integration fixture"),token)).path("id").asText();
  String repo="repo-"+UUID.randomUUID();JsonNode result=data(post("/api/projects/"+project+"/pipelines",
   Map.of("name","Test CI","provider","GITHUB_ACTIONS","repositoryOwner","test-owner","repositoryName",repo,"workflowName","ci.yml","environment","PRODUCTION"),token));
  return new Created(result.path("id").asText(),project,result.path("webhookSecret").asText(),result.path("ingestToken").asText(),repo);
 }
 protected byte[] github(Created p,long externalId,String status,String conclusion,Instant started){
  var root=mapper.createObjectNode();var repository=root.putObject("repository");repository.put("name",p.repository());repository.putObject("owner").put("login","test-owner");
  var run=root.putObject("workflow_run");run.put("id",externalId);run.put("name","Test CI");run.put("path",".github/workflows/ci.yml");
  run.put("status",status);if(conclusion==null)run.putNull("conclusion");else run.put("conclusion",conclusion);
  run.put("head_branch","main");run.put("head_sha","abc123");run.putObject("head_commit").put("message","Integration execution");
  run.putObject("actor").put("login","integration-runner");run.put("html_url","https://github.com/test-owner/"+p.repository()+"/actions/runs/"+externalId);
  run.put("run_started_at",started.toString());run.put("updated_at",started.plusSeconds(60).toString());run.put("run_attempt",1);
  return root.toString().getBytes(StandardCharsets.UTF_8);
 }
 protected ResponseEntity<JsonNode> webhook(Created p,byte[] body,String delivery){
  HttpHeaders headers=new HttpHeaders();headers.set("X-GitHub-Event","workflow_run");headers.set("X-GitHub-Delivery",delivery);
  headers.set("X-Hub-Signature-256",TestFixtures.signature(body,p.secret()));return request(HttpMethod.POST,"/api/webhooks/github/actions",body,null,headers);
 }
 protected String completed(Created p,long externalId,boolean success,Instant started){
  var response=webhook(p,github(p,externalId,"completed",success?"success":"failure",started),UUID.randomUUID().toString());
  String run=data(response).path("runId").asText();settle(run);return run;
 }
 protected void settle(String id){
  await(()->{effects.dispatch(id);var run=mongo.findById(id,com.flowsync.run.PipelineRun.class);return run!=null&&!run.isEffectsPending();});
 }
 protected void await(BooleanSupplier condition){
  long deadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(15);
  while(System.nanoTime()<deadline){if(condition.getAsBoolean())return;try{Thread.sleep(50);}catch(InterruptedException e){Thread.currentThread().interrupt();throw new AssertionError(e);}}
  org.junit.jupiter.api.Assertions.fail("Condition did not become true within 15 seconds");
 }
 public record Created(String id,String projectId,String secret,String token,String repository){@Override public String toString(){return "Created[redacted]";}}
}
