package com.flowsync.integration;
import com.flowsync.support.IntegrationTestSupport;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import static org.junit.jupiter.api.Assertions.*;
class AuthIT extends IntegrationTestSupport{
 @Test void registrationLoginMeLogoutAndRefreshReplay(){
  String email="user@example.invalid";var registered=register(email);assertEquals(201,registered.getStatusCode().value());
  assertEquals("USER",data(registered).path("user").path("role").asText());
  var login=post("/api/auth/login",Map.of("email",email,"password",PASSWORD),null);String access=data(login).path("accessToken").asText();
  assertEquals(email,data(get("/api/auth/me",access)).path("email").asText());
  String original=login.getHeaders().getFirst("Set-Cookie");assertNotNull(original);assertTrue(original.contains("HttpOnly"));assertTrue(original.contains("Secure"));assertTrue(original.contains("SameSite=Strict"));
  HttpHeaders headers=new HttpHeaders();headers.set("Cookie",original.split(";",2)[0]);
  var refresh=request(HttpMethod.POST,"/api/auth/refresh",null,null,headers);String rotated=data(refresh).path("accessToken").asText();
  assertNotEquals(original,refresh.getHeaders().getFirst("Set-Cookie"));
  HttpHeaders replay=new HttpHeaders();replay.set("Cookie",original.split(";",2)[0]);
  assertEquals(401,request(HttpMethod.POST,"/api/auth/refresh",null,null,replay).getStatusCode().value());
  assertEquals(401,get("/api/auth/me",rotated).getStatusCode().value());
  access=data(post("/api/auth/login",Map.of("email",email,"password",PASSWORD),null)).path("accessToken").asText();
  assertEquals(200,post("/api/auth/logout",null,access).getStatusCode().value());assertEquals(401,get("/api/auth/me",access).getStatusCode().value());
 }
 @Test void rejectsRoleInjectionAndInvalidCredentials(){
  assertEquals(400,post("/api/auth/register",Map.of("name","User","email","u@example.invalid","password",PASSWORD,"role","ADMIN"),null).getStatusCode().value());
  assertEquals(401,get("/api/auth/me",null).getStatusCode().value());
  assertEquals(401,get("/api/auth/me","tampered.token.value").getStatusCode().value());
  assertEquals("INVALID_CREDENTIALS",post("/api/auth/login",Map.of("email","missing@example.invalid","password",PASSWORD),null).getBody().path("errorCode").asText());
 }
}
