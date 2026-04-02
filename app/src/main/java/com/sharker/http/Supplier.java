package com.sharker.http;

public interface Supplier<T> {
    T call();
}