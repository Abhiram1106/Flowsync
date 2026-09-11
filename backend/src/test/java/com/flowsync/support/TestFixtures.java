package com.flowsync.support;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.run.*;
import com.flowsync.security.*;
import java.time.*;
import java.util.*;
import org.bson.types.ObjectId;
public final class TestFixtures{
 private TestFixtures(){}
 public static FlowSyncProperties properties(){
  FlowSyncProperties p=new FlowSyncProperties();p.getAuth().setJwtSecret(key());p.getWebhook().setEncryptionKey(key());return p;
 }
 public static String key(){byte[] bytes=new byte[32];new java.security.SecureRandom().nextBytes(bytes);return Base64.getEncoder().encodeToString(bytes);}
 public static PipelineRun run(PipelineStatus status,long duration,Instant started){
  PipelineRun r=new PipelineRun();r.setId(new ObjectId().toHexString());r.setStatus(status);r.setStartedAt(started);
  r.setOrderingAt(started);r.setCreatedAt(started);r.setCompletedAt(started.plusSeconds(duration));r.setDurationSeconds(duration);return r;
 }
 public static UserPrincipal principal(CryptoService crypto){return new UserPrincipal(new ObjectId().toHexString(),"test@example.invalid",Role.USER,crypto.randomToken());}
 public static String signature(byte[] bytes,String secret){
  try{var mac=javax.crypto.Mac.getInstance("HmacSHA256");mac.init(new javax.crypto.spec.SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8),"HmacSHA256"));
   return "sha256="+java.util.HexFormat.of().formatHex(mac.doFinal(bytes));}catch(java.security.GeneralSecurityException e){throw new IllegalStateException(e);}
 }
}
