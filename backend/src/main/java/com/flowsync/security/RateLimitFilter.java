package com.flowsync.security;
import com.flowsync.common.ErrorCode;
import com.flowsync.config.FlowSyncProperties;
import io.github.bucket4j.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class RateLimitFilter extends OncePerRequestFilter{
 private final ConcurrentHashMap<String,Entry> buckets=new ConcurrentHashMap<>();
 private final FlowSyncProperties properties;private final SecurityErrorWriter errors;private final Clock clock;
 public RateLimitFilter(FlowSyncProperties properties,SecurityErrorWriter errors,Clock clock){this.properties=properties;this.errors=errors;this.clock=clock;}
 @Override protected void doFilterInternal(HttpServletRequest r,HttpServletResponse response,FilterChain chain)throws IOException,ServletException{
  String path=r.getServletPath();int limit=0;String group="global";
  if(path.equals("/api/auth/login")||path.equals("/api/auth/register")){limit=properties.getRateLimit().getAuthPerMinute();group="auth";}
  else if(path.equals("/api/webhooks/github/actions")||path.equals("/api/webhooks/ingest")){limit=properties.getRateLimit().getWebhookPerMinute();group="webhook";}
  else if(path.equals("/api/search")){limit=properties.getRateLimit().getSearchPerMinute();group="search";}
  else if(path.startsWith("/api/")&&!path.equals("/api/health")||path.equals("/ws/alerts"))limit=properties.getRateLimit().getAuthenticatedPerMinute();
  if(limit>0&&!"OPTIONS".equals(r.getMethod())){
   Entry entry=bucket(group+":"+r.getRemoteAddr(),limit);
   if(entry==null){reject(r,response,60);return;}
   entry.lastSeen=clock.millis();ConsumptionProbe probe=entry.bucket.tryConsumeAndReturnRemaining(1);
   if(!probe.isConsumed()){reject(r,response,Math.max(1,(probe.getNanosToWaitForRefill()+999999999)/1000000000));return;}
   if("search".equals(group)){
    Entry global=bucket("global:"+r.getRemoteAddr(),properties.getRateLimit().getAuthenticatedPerMinute());
    if(global==null){reject(r,response,60);return;}
    global.lastSeen=clock.millis();ConsumptionProbe globalProbe=global.bucket.tryConsumeAndReturnRemaining(1);
    if(!globalProbe.isConsumed()){reject(r,response,Math.max(1,(globalProbe.getNanosToWaitForRefill()+999999999)/1000000000));return;}
   }
  }
  chain.doFilter(r,response);
 }
 private synchronized Entry bucket(String key,int capacity){
  Entry current=buckets.get(key);if(current!=null)return current;
  if(buckets.size()>=properties.getRateLimit().getMaximumBuckets())return null;
  Entry created=new Entry(Bucket.builder().addLimit(limit->limit.capacity(capacity).refillGreedy(capacity,Duration.ofMinutes(1))).build(),clock.millis());
  buckets.put(key,created);return created;
 }
 private void reject(HttpServletRequest r,HttpServletResponse s,long seconds)throws IOException{s.setHeader("Retry-After",Long.toString(seconds));errors.write(r,s,ErrorCode.RATE_LIMIT_EXCEEDED);}
 @Scheduled(fixedDelay=60000)public void sweep(){long before=clock.millis()-properties.getRateLimit().getBucketIdleMinutes()*60000L;buckets.entrySet().removeIf(e->e.getValue().lastSeen<before);}
 private static final class Entry{private final Bucket bucket;private volatile long lastSeen;private Entry(Bucket bucket,long lastSeen){this.bucket=bucket;this.lastSeen=lastSeen;}}
}
