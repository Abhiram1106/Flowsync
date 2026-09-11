package com.flowsync.unit;
import com.flowsync.security.CryptoService;
import com.flowsync.common.FlowSyncException;
import com.flowsync.support.TestFixtures;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CryptoServiceTest{
 @Test void authenticatedEncryptionAndHashComparison(){
  var crypto=new CryptoService(TestFixtures.properties());String secret=crypto.randomToken();String encrypted=crypto.encrypt(secret);
  assertEquals(secret,crypto.decrypt(encrypted));assertNotEquals(encrypted,crypto.encrypt(secret));
  String[] parts=encrypted.split(":");byte[] bytes=java.util.Base64.getDecoder().decode(parts[1]);bytes[0]^=1;
  assertThrows(FlowSyncException.class,()->crypto.decrypt(parts[0]+":"+java.util.Base64.getEncoder().encodeToString(bytes)));
  assertTrue(crypto.constantTimeHashEquals(crypto.sha256(secret),crypto.sha256(secret)));
  assertFalse(crypto.constantTimeHashEquals(crypto.sha256(secret),crypto.sha256(crypto.randomToken())));
 }
}
