package com.sharker.http;

import com.sharker.bean.BaseEntity;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import io.reactivex.observers.ResourceObserver;

public abstract class CommonSubscriber<T extends BaseEntity> extends ResourceObserver<T> {
    @Override
    public void onNext(T t) {
        if (t != null && t.getCode() == 1000) {
            onSuccess(t);
        } else {
            onError(0, t == null ? "" : t.getMsg());
        }
    }

    @Override
    public void onError(Throwable t) {
        String msg;
        if (t instanceof UnknownHostException) {
            msg = "网络异常";
        } else if (t instanceof SocketTimeoutException) {
            msg = "连接超时";
        } else if (t instanceof ConnectException) {
            msg = "连接出错";
        } else {
            msg = t.getMessage();
        }
        onError(-1, msg);
    }

    @Override
    public void onComplete() {

    }

    public abstract void onSuccess(T t);

    public abstract void onError(int code, String message);
}
