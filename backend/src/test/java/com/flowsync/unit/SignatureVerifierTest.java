package com.flowsync.unit;
import com.flowsync.webhook.SignatureVerifier;
import com.flowsync.support.TestFixtures;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
class SignatureVerifierTest{
 @Test void verifiesExactBytes(){
  var verifier=new SignatureVerifier();String secret=TestFixtures.key();byte[] bytes="{\"run\":1}".getBytes(StandardCharsets.UTF_8);
  String signature=TestFixtures.signature(bytes,secret);
  assertTrue(verifier.verify(bytes,secret,signature));assertFalse(verifier.verify("{ \"run\":1}".getBytes(StandardCharsets.UTF_8),secret,signature));
  assertFalse(verifier.verify(bytes,TestFixtures.key(),signature));assertFalse(verifier.verify(bytes,secret,null));assertFalse(verifier.verify(bytes,secret,"malformed"));
 }
}
