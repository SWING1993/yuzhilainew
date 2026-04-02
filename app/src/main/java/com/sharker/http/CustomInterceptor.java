package com.sharker.http;

import okhttp3.Interceptor;

public abstract class CustomInterceptor implements Interceptor {
    private boolean isNetInterceptor = false;

    public boolean isNetInterceptor() {
        return isNetInterceptor;
    }

    public CustomInterceptor setNetInterceptor(boolean netInterceptor) {
        isNetInterceptor = netInterceptor;
        return this;
    }
}