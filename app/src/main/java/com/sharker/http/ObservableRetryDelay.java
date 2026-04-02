package com.sharker.http;

import androidx.annotation.NonNull;

import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.functions.Function;

public class ObservableRetryDelay implements Function<Observable<Throwable>, ObservableSource<?>> {

    private final Function<Throwable, RetryConfig> provider;

    private int retryCount;

    public ObservableRetryDelay(@NonNull Function<Throwable, RetryConfig> provider) {
        this.provider = provider;
    }

    @Override
    public ObservableSource<?> apply(Observable<Throwable> throwableObservable) throws Exception {
        return throwableObservable
                .flatMap(throwable -> {
                    RetryConfig retryConfig = provider.apply(throwable);
                    final long delay = retryConfig.getDelay();
                    final Throwable error = throwable;
                    if (++retryCount <= retryConfig.getMaxRetries()) {
                        return retryConfig
                                .getRetryCondition()
                                .call()
                                .flatMapObservable((Function<Boolean, ObservableSource<?>>) retry -> {
                                    if (retry)
                                        return Observable.timer(delay, TimeUnit.MILLISECONDS);
                                    else
                                        return Observable.error(error);
                                });
                    }
                    return Observable.error(throwable);
                });
    }
}