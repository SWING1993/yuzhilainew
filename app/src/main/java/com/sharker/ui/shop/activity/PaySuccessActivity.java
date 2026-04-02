package com.sharker.ui.shop.activity;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.sharker.R;
import com.sharker.app.Constant;
import com.sharker.base.BaseActivity;
import com.sharker.receiver.AppReceiver;
import com.sharker.ui.main.MainActivity;
import com.sharker.ui.user.activity.MyOrderActivity;
import com.sharker.widget.TopBar;

import butterknife.BindView;
import butterknife.OnClick;

public class PaySuccessActivity extends BaseActivity {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.bn2)
    Button bn2;

    @BindView(R.id.des)
    TextView des;

    public static void launch(Context context, String type) {
        Intent intent = new Intent(context, PaySuccessActivity.class);
        intent.putExtra("type", type);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_pay_success;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.pay_success)).setNavigationOnClickListener(v ->
                toHome());

        String type = getIntent().getStringExtra("type");
        if ("2".equals(type)) {
            bn2.setVisibility(View.VISIBLE);
        } else if ("1".equals(type)) {
            bn2.setVisibility(View.GONE);
        } else if ("4".equals(type)) {
            AppReceiver.sendToBroadcast(this, Constant.LIVE_RESERVE, null);
            bn2.setVisibility(View.GONE);
        }else  if ("11".equals(type)){
            bn2.setVisibility(View.GONE);
            des.setText("您的报名资料需要审核，如有问题会 第一时间通知，请耐心等待~");
        }
    }

    @OnClick(R.id.bn)
    void toHome() {
        startActivity(new Intent(this, MainActivity.class));
    }

    @OnClick(R.id.bn2)
    void toOrder() {
        startActivity(new Intent(this, MyOrderActivity.class));
        onBackPressed();
    }

}
