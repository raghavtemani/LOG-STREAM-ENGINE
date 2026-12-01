package com.logstream.config;
import org.springframework.context.annotation.*;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.beans.factory.annotation.Value;
import java.util.concurrent.ThreadPoolExecutor;
@Configuration
public class AsyncConfig {
 @Bean("logExecutor") public TaskExecutor logExecutor(
  @Value("${logstream.processing.core-pool-size:4}") int core,
  @Value("${logstream.processing.max-pool-size:8}") int max,
  @Value("${logstream.processing.queue-capacity:1000}") int queue) {
  ThreadPoolTaskExecutor e=new ThreadPoolTaskExecutor();
  e.setCorePoolSize(core); e.setMaxPoolSize(max); e.setQueueCapacity(queue);
  e.setThreadNamePrefix("log-worker-");
  e.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
  e.initialize(); return e;
 }
}
