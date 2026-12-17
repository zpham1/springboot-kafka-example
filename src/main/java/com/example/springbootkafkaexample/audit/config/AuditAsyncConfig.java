package com.example.springbootkafkaexample.audit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.beans.factory.annotation.Value;

import java.util.concurrent.Executor;

@Configuration
public class AuditAsyncConfig {

    @Bean(name = "auditExecutor")
    public Executor auditExecutor(
            @Value("${audit.async.core-pool-size:2}") int corePoolSize,
            @Value("${audit.async.max-pool-size:4}") int maxPoolSize,
            @Value("${audit.async.queue-capacity:500}") int queueCapacity,
            @Value("${audit.async.thread-name-prefix:wishlist-audit-}") String threadNamePrefix
    ) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.initialize();
        return executor;
    }
}
