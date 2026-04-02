package com.sharker.ui.user.activity;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

import com.sharker.R;
import com.sharker.app.Constant;
import com.sharker.base.BaseActivity;
import com.sharker.widget.AlertDialog;
import com.sharker.widget.TopBar;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

import butterknife.BindView;
import butterknife.OnClick;

public class OnlineCounselActivity extends BaseActivity {

    @BindView(R.id.top_bar)
    TopBar topBar;

    private IWXAPI api;

    @Override
    public int layout() {
        return R.layout.activity_online_counsel;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.online_counsel)).setNavigationOnClickListener(v ->
                onBackPressed());
        api = WXAPIFactory.createWXAPI(this, Constant.WX_APP_ID, false);
        api.registerApp(Constant.WX_APP_ID);
    }

    @OnClick(R.id.bn_add)
    public void add() {
        ClipboardManager mClipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData mClipData = ClipData.newPlainText("Label", "yuzhilai111");
        if (mClipboardManager != null) {
            mClipboardManager.setPrimaryClip(mClipData);
        }
        new AlertDialog.MessageBuilder(this)
                .setTitle(getString(R.string.tip))
                .setContent(getString(R.string.copy_clipboard_add_wx))
                .setOnConfirmClickListener(v1 -> api.openWXApp())
                .setOnCancelClickListener(null)
                .show();
    }

}
