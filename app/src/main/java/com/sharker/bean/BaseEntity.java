package com.sharker.bean;

public class BaseEntity<T> {
    private final int code;
    private T result;
    private final String msg;

    public BaseEntity(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public T getResult() {
        return result;
    }

    public String getMsg() {
        return msg;
    }

    public void setResult(T result) {
        this.result = result;
    }
}
