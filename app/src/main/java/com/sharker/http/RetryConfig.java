package com.sharker.http;

import androidx.annotation.NonNull;

import io.reactivex.Single;

public class RetryConfig {

    private static final int DEFAULT_RETRY_TIMES = 1;
    private static final int DEFAULT_DELAY_DURATION = 1000;
    private static final Supplier<Single<Boolean>> DEFAULT_FUNCTION = () -> Single.just(false);

    private final int maxRetries;
    private final int delay;

    private final Supplier<Single<Boolean>> retryCondition;

    public RetryConfig() {
        this(DEFAULT_RETRY_TIMES, DEFAULT_DELAY_DURATION, DEFAULT_FUNCTION);
    }

    public RetryConfig(int maxRetries) {
        this(maxRetries, DEFAULT_DELAY_DURATION, DEFAULT_FUNCTION);
    }

    public RetryConfig(int maxRetries,
                       int delay) {
        this(maxRetries, delay, DEFAULT_FUNCTION);
    }

    public RetryConfig(Supplier<Single<Boolean>> retryCondition) {
        this(DEFAULT_RETRY_TIMES, DEFAULT_DELAY_DURATION, retryCondition);
    }

    public RetryConfig(int maxRetries,
                       int delay,
                       @NonNull Supplier<Single<Boolean>> retryCondition) {
        this.maxRetries = maxRetries;
        this.delay = delay;
        this.retryCondition = retryCondition;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public int getDelay() {
        return delay;
    }

    public Supplier<Single<Boolean>> getRetryCondition() {
        return retryCondition;
    }
}