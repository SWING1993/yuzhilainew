package com.sharker.util;

import android.content.Context;
import android.text.TextUtils;

import com.sharker.bean.pay.WxBuilder;
import com.tencent.mm.opensdk.modelpay.PayReq;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

/**
 * Created by chaohx on 2017/7/5.
 */

public class WxPayUtils {

    /**
     * 调起微信支付的方法,不需要在客户端签名
     **/
    public static void toWXPayNotSign(Context context, WxBuilder builder) {
        IWXAPI iwxapi = WXAPIFactory.createWXAPI(context, null);
        iwxapi.registerApp(builder.getAppid());

        PayReq request = new PayReq();
        request.appId = builder.getAppid();
        request.partnerId = builder.getPartnerid();
        request.prepayId = builder.getPrepayid();
        request.packageValue = builder.getPackageX();
        request.nonceStr = builder.getNoncestr();
        request.timeStamp = builder.getTimestamp();
        request.sign = builder.getSign();
        if (!TextUtils.isEmpty(builder.getExt())) {
            request.extData = builder.getExt();
        }
        iwxapi.sendReq(request);
    }

}
