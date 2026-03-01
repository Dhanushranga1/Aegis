package com.aegis.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration for the asynchronous task executor used by the reconciliation engine.
 *
 * <p>The reconciliation service processes traffic logs asynchronously so that Kong's
 * HTTP log plugin receives a fast response while background threads perform the
 * OpenAPI comparison work. Thread pool sizes are configurable via {@code application.yml}.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Configuration
public class AsyncConfig implements AsyncConfigurer {

    @Value("${aegis.async.core-pool-size:4}")
    private int corePoolSize;

    @Value("${aegis.async.max-pool-size:16}")
    private int maxPoolSize;

    @Value("${aegis.async.queue-capacity:500}")
    private int queueCapacity;

    @Value("${aegis.async.thread-name-prefix:aegis-async-}")
    private String threadNamePrefix;

    /**
     * Creates and configures the shared async task executor.
     * This executor is used by all {@code @Async}-annotated methods in the application.
     *
     * @return configured {@link ThreadPoolTaskExecutor}
     */
    @Bean(name = "taskExecutor")
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
