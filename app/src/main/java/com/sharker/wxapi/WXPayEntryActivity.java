package com.sharker.wxapi;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.sharker.app.Constant;
import com.sharker.receiver.AppReceiver;
import com.sharker.util.ToastUtils;
import com.tencent.mm.opensdk.constants.ConstantsAPI;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.modelpay.PayResp;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

public class WXPayEntryActivity extends AppCompatActivity implements IWXAPIEventHandler {
    private IWXAPI api;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        api = WXAPIFactory.createWXAPI(this, Constant.WX_APP_ID);
        api.handleIntent(getIntent(), this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        api.handleIntent(intent, this);
    }


    @Override
    public void onResp(BaseResp resp) {
        if (resp.getType() == ConstantsAPI.COMMAND_PAY_BY_WX) {
            if (resp.errCode == 0) {
                final String ext = ((PayResp) resp).extData;
                Bundle bundle = null;
                if (!TextUtils.isEmpty(ext)) {
                    bundle = new Bundle();
                    bundle.putString("extData", ext);
                }
                AppReceiver.sendToBroadcast(this, Constant.ACTION_WX_PAY_SUCCESS, bundle);
            } else if (resp.errCode == -1) {
                ToastUtils.show(this, "支付失败", Toast.LENGTH_LONG);
            } else if (resp.errCode == -2) {
                ToastUtils.show(this, "支付取消", Toast.LENGTH_LONG);
            }
            finish();
        }
    }

    @Override
    public void onReq(BaseReq baseReq) {

    }

}