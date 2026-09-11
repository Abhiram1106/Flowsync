package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import static org.junit.jupiter.api.Assertions.*;
class AdminSecurityIT extends IntegrationTestSupport{
 @Test void allAdminEndpointsRejectUser(){
  var registered=data(register("ordinary@example.invalid"));String user=registered.path("accessToken").asText(),id=registered.path("user").path("id").asText();
  for(String path:new String[]{"/api/admin/users","/api/admin/system-health","/api/audit-logs","/actuator/info"})assertEquals(403,get(path,user).getStatusCode().value(),path);
  assertEquals(403,request(HttpMethod.PATCH,"/api/admin/users/"+id+"/role",Map.of("role","ADMIN"),user,new HttpHeaders()).getStatusCode().value());
  assertEquals(403,request(HttpMethod.PATCH,"/api/admin/users/"+id+"/status",Map.of("enabled",false),user,new HttpHeaders()).getStatusCode().value());
  assertEquals(200,request(HttpMethod.PATCH,"/api/admin/users/"+id+"/status",Map.of("enabled",false),admin,new HttpHeaders()).getStatusCode().value());
  assertEquals(401,get("/api/auth/me",user).getStatusCode().value());
 }
 @Test void cannotDemoteOrDisableSelf(){
  String id=data(get("/api/auth/me",admin)).path("id").asText();
  assertEquals(409,request(HttpMethod.PATCH,"/api/admin/users/"+id+"/role",Map.of("role","USER"),admin,new HttpHeaders()).getStatusCode().value());
  assertEquals(409,request(HttpMethod.PATCH,"/api/admin/users/"+id+"/status",Map.of("enabled",false),admin,new HttpHeaders()).getStatusCode().value());
 }
}
