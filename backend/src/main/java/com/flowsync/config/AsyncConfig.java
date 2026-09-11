package com.flowsync.config;
import java.util.concurrent.ThreadPoolExecutor;
import org.slf4j.MDC;
import org.springframework.context.annotation.*;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
@Configuration(proxyBeanMethods=false)
public class AsyncConfig{
 @Bean(name="alertExecutor")public ThreadPoolTaskExecutor alertExecutor(){
  ThreadPoolTaskExecutor executor=new ThreadPoolTaskExecutor();executor.setCorePoolSize(2);executor.setMaxPoolSize(4);
  executor.setQueueCapacity(500);executor.setThreadNamePrefix("flowsync-alert-");
  executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
  executor.setWaitForTasksToCompleteOnShutdown(true);executor.setAwaitTerminationSeconds(15);
  executor.setTaskDecorator(task->{var context=MDC.getCopyOfContextMap();return ()->{var previous=MDC.getCopyOfContextMap();
   try{if(context!=null)MDC.setContextMap(context);else MDC.clear();task.run();}
   finally{if(previous!=null)MDC.setContextMap(previous);else MDC.clear();}
  };});return executor;
 }
}
