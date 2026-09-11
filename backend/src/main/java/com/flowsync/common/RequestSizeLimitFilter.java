package com.flowsync.common;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.security.SecurityErrorWriter;
import jakarta.servlet.*;import jakarta.servlet.http.*;
import java.io.*;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class RequestSizeLimitFilter extends OncePerRequestFilter{
 private final int maximum;private final SecurityErrorWriter errors;
 public RequestSizeLimitFilter(FlowSyncProperties properties,SecurityErrorWriter errors){this.maximum=properties.getWebhook().getMaximumBodyBytes();this.errors=errors;}
 @Override protected boolean shouldNotFilter(HttpServletRequest r){return !r.getServletPath().startsWith("/api/")||!("POST".equals(r.getMethod())||"PUT".equals(r.getMethod())||"PATCH".equals(r.getMethod()));}
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws IOException,ServletException{
  if(request.getContentLengthLong()>maximum){errors.write(request,response,ErrorCode.REQUEST_TOO_LARGE);return;}
  byte[] bytes=request.getInputStream().readNBytes(maximum+1);
  if(bytes.length>maximum){errors.write(request,response,ErrorCode.REQUEST_TOO_LARGE);return;}
  chain.doFilter(new HttpServletRequestWrapper(request){
   @Override public ServletInputStream getInputStream(){
    ByteArrayInputStream input=new ByteArrayInputStream(bytes);
    return new ServletInputStream(){
     public int read(){return input.read();}public boolean isFinished(){return input.available()==0;}public boolean isReady(){return true;}
     public void setReadListener(ReadListener listener){throw new IllegalStateException("Synchronous request processing only");}
    };
   }
   @Override public BufferedReader getReader(){return new BufferedReader(new InputStreamReader(getInputStream(),java.nio.charset.StandardCharsets.UTF_8));}
  },response);
 }
}
