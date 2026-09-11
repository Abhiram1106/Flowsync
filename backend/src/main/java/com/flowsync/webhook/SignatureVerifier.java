package com.flowsync.webhook;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;
@Component
public class SignatureVerifier{
 public boolean verify(byte[] raw,String secret,String signature){
  if(raw==null||secret==null||signature==null||!signature.matches("sha256=[a-fA-F0-9]{64}"))return false;
  try {
   Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
   return MessageDigest.isEqual(mac.doFinal(raw),HexFormat.of().parseHex(signature.substring(7)));
  }catch(GeneralSecurityException|IllegalArgumentException error){return false;}
 }
}
