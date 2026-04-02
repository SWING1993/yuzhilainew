package com.sharker.util;

import androidx.fragment.app.FragmentActivity;

import com.alipay.sdk.app.AuthTask;
import com.alipay.sdk.app.PayTask;
import com.sharker.bean.pay.AliPayResult;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * Created by chaohx on 2017/7/5.
 */

public class AliPayUtils {

    public interface AliPayCallback {
        void onSuccess();

        void onError(String error);
    }

    public interface AliAuthCallback {
        void onSuccess(String uid);

        void onError(String error);
    }

    /**
     * 吊起支付
     *
     * @param activity  activity
     * @param orderInfo 订单信息，从服务器获取
     * @param callback  支付回调
     */
    public static void toPay(FragmentActivity activity, String orderInfo, AliPayCallback callback) {
        Observable.just(orderInfo)
                .map(s -> new PayTask(activity).payV2(orderInfo, true))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(RxLifecycleUtils.bindLifecycle(activity))
                .subscribe(map -> resolvePayCallback(new AliPayResult(map), callback),
                        throwable -> callback.onError(throwable.getMessage()));
    }

    /*
            返回码	含义
            9000	订单支付成功
            8000	正在处理中，支付结果未知（有可能已经支付成功），请查询商户订单列表中订单的支付状态
            4000	订单支付失败
            5000	重复请求
            6001	用户中途取消
            6002	网络连接出错
            6004	支付结果未知（有可能已经支付成功），请查询商户订单列表中订单的支付状态
            其它	其它支付错误
           */
    private static void resolvePayCallback(final AliPayResult payResult, final AliPayCallback callback) {
        switch (payResult.getResultStatus()) {
            case "9000":
                callback.onSuccess();
                break;
            case "8000":
            case "6004":
                callback.onError("正在处理中");
                break;
            case "4000":
                callback.onError("订单支付失败");
                break;
            case "5000":
                callback.onError("重复请求");
                break;
            case "6001":
                callback.onError("已取消支付");
                break;
            case "6002":
                callback.onError("网络连接出错");
                break;
            default:
                callback.onError("支付失败");
                break;
        }
    }

    /**
     * 吊起授权
     *
     * @param activity activity
     * @param authInfo 授权信息
     * @param callback 授权回调
     */
    public static void toAuth(FragmentActivity activity, String authInfo, AliAuthCallback callback) {
        Observable.just(authInfo)
                .map(s -> new AuthTask(activity).authV2(authInfo, true))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(RxLifecycleUtils.bindLifecycle(activity))
                .subscribe(map -> resolveAuthCallback(new AliPayResult(map), callback),
                        throwable -> callback.onError(throwable.getMessage()));
    }

    /*
        状态码（resultStatus）	状态描述
            9000	请求处理成功
            4000	系统异常
            6001	用户中途取消
            6002	网络连接出错
        状态码（result_code）	状态描述
            200	业务处理成功，会返回authCode
            1005	账户已冻结，如有疑问，请联系支付宝技术支持
            202	系统异常，请稍后再试或联系支付宝技术支持
     */
    private static void resolveAuthCallback(final AliPayResult authResult, final AliAuthCallback callback) {
        switch (authResult.getResultStatus()) {
            case "9000":
                Map<String, String> resultMap = new HashMap<>();
                String[] results = authResult.getResult().split("&");
                for (String result : results) {
                    String[] keyValue = result.split("=");
                    resultMap.put(keyValue[0], keyValue[1]);
                }
                if ("200".equals(resultMap.get("result_code"))) {
                    callback.onSuccess(resultMap.get("user_id"));
                } else {
                    callback.onError("授权失败");
                }
                break;
            case "4000":
                callback.onError("系统异常");
                break;
            case "6001":
                callback.onError("已取消授权");
                break;
            case "6002":
                callback.onError("网络连接出错");
                break;
            default:
                callback.onError("授权失败");
                break;
        }
    }
}
