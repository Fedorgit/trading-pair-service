package io.github.fedorgit.tradingpairservice.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.RetryListener;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableRetry
@EnableScheduling
@Slf4j
public class SchedulingRetryConfig {

    @Bean
    public RetryListener retryLoggingListener() {
        return new RetryListener() {
            @Override
            public <T, E extends Throwable> void onError(
                    RetryContext context,
                    RetryCallback<T, E> callback,
                    Throwable throwable
            ) {
                log.warn("Retry attempt #{} failed for method '{}'. Reason: {}",
                        context.getRetryCount(),
                        context.getAttribute(RetryContext.NAME),
                        throwable.getMessage());
            }
        };
    }

}
