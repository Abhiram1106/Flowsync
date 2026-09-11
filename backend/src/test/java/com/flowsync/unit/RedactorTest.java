package com.flowsync.unit;
import com.flowsync.common.Redactor;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RedactorTest{
 @Test void removesNestedSensitiveKeysAndExceptionMessages(){
  Redactor r=new Redactor();var d=r.document(Map.of("sender",Map.of("email","hidden"),"safe",List.of(Map.of("access_token","hidden","message","visible")),
   "webhookSecret","hidden","installation",123));
  assertFalse(d.toJson().contains("hidden"));assertTrue(d.toJson().contains("visible"));
  assertFalse(r.text("Authorization: Bearer hidden",100).contains("hidden"));
  Throwable safe=r.safeThrowable(new IllegalArgumentException("password=hidden"));assertFalse(safe.toString().contains("hidden"));assertTrue(safe.getStackTrace().length>0);
 }
}
