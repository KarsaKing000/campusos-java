package com.campusos.ai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AiAsyncConfiguration {
    @Bean(name = "aiTaskExecutor")
    public Executor aiTaskExecutor(@Value("${campusos.ai.max-concurrent-tasks:4}") int maxConcurrentTasks) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(Math.max(1, maxConcurrentTasks));
        executor.setMaxPoolSize(Math.max(2, maxConcurrentTasks * 2));
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("campusos-ai-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.initialize();
        return executor;
    }
}
