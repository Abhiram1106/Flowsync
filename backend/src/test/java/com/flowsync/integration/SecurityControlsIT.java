package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import com.flowsync.security.*;
import com.flowsync.auth.RefreshSessionService;
import com.flowsync.config.FlowSyncProperties;
import java.time.*;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.*;
import org.springframework.http.*;
import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(OutputCaptureExtension.class)
class SecurityControlsIT extends IntegrationTestSupport{
 @Autowired FlowSyncProperties properties;
 @Autowired SecurityErrorWriter errorWriter;
 @Test void limiterReturns429WithRetryAfter()throws Exception{
  var limiter=new RateLimitFilter(com.flowsync.support.TestFixtures.properties(),errorWriter,Clock.systemUTC());
  for(int i=0;i<6;i++){
   var request=new org.springframework.mock.web.MockHttpServletRequest("POST","/api/auth/login");request.setServletPath("/api/auth/login");request.setRemoteAddr("192.0.2.10");
   var response=new org.springframework.mock.web.MockHttpServletResponse();limiter.doFilter(request,response,new org.springframework.mock.web.MockFilterChain());
   assertEquals(i<5?200:429,response.getStatus());if(i==5)assertNotNull(response.getHeader("Retry-After"));
  }
 }
 @Test void capturedLogsDoNotContainPipelineSecretOrSignature(CapturedOutput output){
  Created p=pipeline(admin);completed(p,41,false,Instant.now().minusSeconds(120));
  assertFalse(output.getAll().contains(p.secret()));assertFalse(output.getAll().contains(p.token()));
  var errors=get("/api/runs?size=0",admin);assertEquals(400,errors.getStatusCode().value());
  assertNotNull(errors.getHeaders().getFirst("X-Correlation-Id"));assertFalse(errors.getBody().path("correlationId").asText().isBlank());
  assertFalse(errors.getBody().toString().contains("Exception"));
 }
 @Test void expiredSignedTokenFailsBeforeResourceAccess(){
  var user=mongo.findOne(new org.springframework.data.mongodb.core.query.Query(),com.flowsync.auth.User.class);
  String family=user.getRefreshSessions().getFirst().getFamilyId();Instant old=Instant.now().minusSeconds(3600);
  String expired=new JwtService(properties,Clock.fixed(old,ZoneOffset.UTC)).issue(RefreshSessionService.principal(user,family),old.plusSeconds(7200)).value();
  assertEquals("TOKEN_EXPIRED",get("/api/projects",expired).getBody().path("errorCode").asText());
 }
 @Test void overlargeBodyRejectedAndRegexLiteralEscaped(){
  Created p=pipeline(admin);assertEquals(413,post("/api/projects",Map.of("name","x".repeat(1100000)),admin).getStatusCode().value());
  assertEquals(0,data(get("/api/projects?search=.*",admin)).path("totalElements").asInt());
  HttpHeaders headers=new HttpHeaders();headers.setOrigin("https://untrusted.invalid");headers.setContentType(MediaType.APPLICATION_JSON);
  var response=http.exchange("/api/auth/refresh",HttpMethod.POST,new HttpEntity<>(null,headers),com.fasterxml.jackson.databind.JsonNode.class);
  assertEquals(403,response.getStatusCode().value());
 }
}
