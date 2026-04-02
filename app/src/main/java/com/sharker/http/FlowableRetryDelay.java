package com.sharker.http;

import androidx.annotation.NonNull;

import org.reactivestreams.Publisher;

import java.util.concurrent.TimeUnit;

import io.reactivex.Flowable;
import io.reactivex.functions.Function;

public class FlowableRetryDelay implements Function<Flowable<Throwable>, Publisher<?>> {

    private final Function<Throwable, RetryConfig> provider;

    private int retryCount;

    public FlowableRetryDelay(@NonNull Function<Throwable, RetryConfig> provider) {
        this.provider = provider;
    }

    @Override
    public Publisher<?> apply(@NonNull Flowable<Throwable> throwableFlowable) {
        return throwableFlowable
                .flatMap(throwable -> {
                    RetryConfig retryConfig = provider.apply(throwable);
                    final long delay = retryConfig.getDelay();
                    final Throwable error = throwable;

                    if (++retryCount <= retryConfig.getMaxRetries()) {

                        return retryConfig
                                .getRetryCondition()
                                .call()
                                .flatMapPublisher((Function<Boolean, Publisher<?>>) retry -> {
                                    if (retry)
                                        return Flowable.timer(delay, TimeUnit.MILLISECONDS);
                                    else
                                        return Flowable.error(error);
                                });
                    }
                    return Flowable.error(throwable);
                });
    }
}