package com.flowsync.config;
import com.flowsync.security.RateLimitFilter;
import com.flowsync.common.RequestSizeLimitFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.*;
@Configuration(proxyBeanMethods=false)
public class RateLimitConfig{
 @Bean public FilterRegistrationBean<RateLimitFilter> rateLimitRegistration(RateLimitFilter filter){
  var registration=new FilterRegistrationBean<>(filter);registration.setEnabled(false);return registration;
 }
 @Bean public FilterRegistrationBean<RequestSizeLimitFilter> sizeLimitRegistration(RequestSizeLimitFilter filter){
  var registration=new FilterRegistrationBean<>(filter);registration.setEnabled(false);return registration;
 }
}
