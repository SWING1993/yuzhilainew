package com.sharker.ui.main;


import android.webkit.JavascriptInterface;

import com.sharker.ui.user.activity.ApplyForAgentReslutActivity;
import com.sharker.util.ToastUtils;

import java.lang.ref.WeakReference;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;

public class Native {
    private final WeakReference<H5Activity> activity;
    private final CompositeDisposable disposables;

    public Native(H5Activity activity) {
        this.activity = new WeakReference<>(activity);
        disposables = new CompositeDisposable();
    }

    /**
     * 跳转学院
     *
     * @param from 标志位
     */
    @JavascriptInterface
    public void toCourse(final int from) {
        if (activity.get() != null) {
            activity.get().finish();
        }
    }

    /**
     * 会员购买
     *
     * @param type 购买类型
     * @deprecated Use {@link #appPay(String)} ()} instead.
     */
    @SuppressWarnings("deprecation")
    @Deprecated
    @JavascriptInterface
    public void vipPay(int type) {
        if (activity.get() != null) {
            disposables.add(Observable.just(type)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(integer -> {
                        if (activity.get() != null) {
                            activity.get().vipPay(integer);
                        }
                    }, throwable -> {
                        if (activity.get() != null) {
                            ToastUtils.show(activity.get(), throwable.getMessage());
                        }
                    }));
        }
    }

    /**
     * 直播预约
     *
     * @param reserve 预约信息
     * @deprecated Use {@link #appPay(String)} ()} instead.
     */
    @SuppressWarnings("deprecation")
    @Deprecated
    @JavascriptInterface
    public void livePay(String reserve) {
        if (activity.get() != null) {
            disposables.add(Observable.just(reserve)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(s -> {
                        if (activity.get() != null) {
                            activity.get().livePay(s);
                        }
                    }, throwable -> {
                        if (activity.get() != null) {
                            ToastUtils.show(activity.get(), throwable.getMessage());
                        }
                    }));
        }
    }

    /**
     * 直播预约
     *
     * @param json 需求参数
     */
    @JavascriptInterface
    public void appPay(String json) {
        if (activity.get() != null) {
            disposables.add(Observable.just(json)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(s -> {
                        if (activity.get() != null) {
                            activity.get().appPay(s);
                        }
                    }, throwable -> {
                        if (activity.get() != null) {
                            ToastUtils.show(activity.get(), throwable.getMessage());
                        }
                    }));
        }
    }

    /**
     * 选择专栏直播课程
     *
     * @param liveId 直播课程ID
     */
    @JavascriptInterface
    public void didSelectLive(String liveId) {
        if (activity.get() != null) {
            disposables.add(Observable.just(liveId)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(s -> {
                        if (activity.get() != null) {
                            activity.get().didSelectLive(s);
                        }
                    }, throwable -> {
                        if (activity.get() != null) {
                            ToastUtils.show(activity.get(), throwable.getMessage());
                        }
                    }));
        }
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @JavascriptInterface
    public String getUserInfo() {
        System.out.println("wwwwwwwwwwwwwwwwwww");
        if (activity.get() != null) {
            return activity.get().getUserInfo();
        }
        return null;
    }

    /**
     * 设置分享内容
     *
     * @param json 标题、内容、链接、图片
     */
    @JavascriptInterface
    public void updateAppShareData(String json) {
        if (activity.get() != null) {
            disposables.add(Observable.just(json)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(s -> {
                        if (activity.get() != null) {
                            activity.get().updateAppShareData(s);
                        }
                    }, throwable -> {
                        if (activity.get() != null) {
                            ToastUtils.show(activity.get(), throwable.getMessage());
                        }
                    }));
        }
    }

    /**
     * 吊起分享方法
     */
    @JavascriptInterface
    public void nativeShareAction() {
        if (activity.get() != null) {
            disposables.add(Observable.just("分享")
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(s -> {
                        if (activity.get() != null) {
                            activity.get().nativeShareAction();
                        }
                    }, throwable -> {
                        if (activity.get() != null) {
                            ToastUtils.show(activity.get(), throwable.getMessage());
                        }
                    }));
        }
    }

    /**
     * 设置退款
     */
    @JavascriptInterface
    public void setRefundAction(String json) {
        if (activity.get() != null) {
            disposables.add(Observable.just(json)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(s -> {
                        if (activity.get() != null) {
                            activity.get().setRefundAction(s);
                        }
                    }, throwable -> {
                        if (activity.get() != null) {
                            ToastUtils.show(activity.get(), throwable.getMessage());
                        }
                    }));
        }
    }

    /**
     * 设置退款
     */
    @JavascriptInterface
    public void toBackstage() {
        if (activity.get() != null) {
            ApplyForAgentReslutActivity.launch(activity.get(), 0);
            activity.get().finish();
        }
    }

    public void release() {
        disposables.dispose();
    }
}