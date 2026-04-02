package com.sharker.http;

import com.sharker.app.Constant;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;

public class OkHttpClientFactory {

    public static OkHttpClientFactory getInstance() {
        return SingleHolder.INSTANCE;
    }

    private static class SingleHolder {
        private static final OkHttpClientFactory INSTANCE = new OkHttpClientFactory();
    }

    public OkHttpClient getOkHttpClient(CustomInterceptor... interceptors) {
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        if (interceptors != null) {
            for (CustomInterceptor interceptor : interceptors) {
                if (interceptor.isNetInterceptor()) {
                    builder.addNetworkInterceptor(interceptor);
                } else {
                    builder.addInterceptor(interceptor);
                }
            }
        }
        return builder.connectTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
                .build();
    }

    public OkHttpClient getOkHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(Constant.TIMEOUT, TimeUnit.SECONDS)
                .build();
    }

}
