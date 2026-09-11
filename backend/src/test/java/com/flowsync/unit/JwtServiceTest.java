package com.flowsync.unit;
import com.flowsync.security.*;import com.flowsync.common.*;import com.flowsync.support.TestFixtures;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class JwtServiceTest{
 @Test void issueValidateRejectExpiryAndTampering(){
  var p=TestFixtures.properties();Clock clock=Clock.fixed(Instant.parse("2026-05-27T12:00:00Z"),ZoneOffset.UTC);
  var crypto=new CryptoService(p);var user=TestFixtures.principal(crypto);var jwt=new JwtService(p,clock);
  String token=jwt.issue(user,clock.instant().plusSeconds(3600)).value();
  assertEquals(user.getId(),jwt.verify(token).userId());assertEquals(user.getSessionId(),jwt.verify(token).sessionId());
  var expired=new JwtService(p,Clock.offset(clock,Duration.ofMinutes(16)));
  assertEquals(ErrorCode.TOKEN_EXPIRED,assertThrows(FlowSyncException.class,()->expired.verify(token)).errorCode());
  assertThrows(FlowSyncException.class,()->new JwtService(TestFixtures.properties(),clock).verify(token));
  assertThrows(FlowSyncException.class,()->jwt.verify(token.substring(0,token.indexOf('.'))+".tampered.signature"));
 }
}
