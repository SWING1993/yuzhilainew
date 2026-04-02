package com.sharker.http;

import androidx.fragment.app.FragmentActivity;

import com.sharker.app.PersistentStorage;
import com.sharker.bean.BaseEntity;
import com.sharker.util.ToastUtils;

import org.json.JSONException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import io.reactivex.Observable;
import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;

public class RxExceptionUtils {

    private static final int STATUS_UNAUTHORIZED = 1100;
    private static final int STATUS_SUCCESS = 1000;

    public static <T extends BaseEntity> GlobalErrorTransformer<T> handleGlobalError(FragmentActivity activity) {

        return new GlobalErrorTransformer<>(
                // 通过onNext流中数据的状态进行操作
                it -> {
                    if (it.getCode() == STATUS_UNAUTHORIZED) {
                        return Observable.error(new TokenExpiredException());
                    } else if (it.getCode() != STATUS_SUCCESS) {
                        return Observable.error(new ServerRefusedException(it.getMsg()));
                    } else {
                        return Observable.just(it);
                    }
                },
                // 通过onError中Throwable状态进行操作
                error -> {
                    if (error instanceof ConnectException) {
                        return Observable.error(new ConnectFailedAlertDialogException("连接出错"));
                    } else if (error instanceof UnknownHostException) {
                        return Observable.error(new ConnectFailedAlertDialogException("网络异常"));
                    } else if (error instanceof SocketTimeoutException) {
                        return Observable.error(new ConnectFailedAlertDialogException("连接超时"));
                    } else {
                        return Observable.error(error);
                    }
                },
                error -> {
//                    if (error instanceof ConnectFailedAlertDialogException) {
//                        return new RetryConfig(
//                                () -> RxDialog.showErrorDialog(activity, error.getMessage())
//                                        .flatMap(Single::just));
//                    }

                    if (error instanceof TokenExpiredException) {
                        return new RetryConfig(() -> {
                            ToastUtils.show(activity, "用户信息失效，请重新登录！");
                            PersistentStorage.INSTANCE.setUserToken("");
                            PersistentStorage.INSTANCE.setUserInfo(null);
                            return new NavigatorFragment()
                                    .startLoginForResult(activity)
                                    .flatMap((Function<Boolean, SingleSource<Boolean>>) Single::just);
                        }
                        );
                    }
                    // 其它异常都不重试
                    return new RetryConfig();
                },
                throwable -> {
                    if (throwable instanceof JSONException) {
                        ToastUtils.show(activity, "全局异常捕获-Json解析异常！");
                    }
                }
        );
    }
}