package com.sharker.ui.user.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.sharker.R;
import com.sharker.app.Constant;
import com.sharker.app.PersistentStorage;
import com.sharker.base.BaseActivity;
import com.sharker.bean.UserData;
import com.sharker.ui.UnRegisterActivity;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;
import com.umeng.socialize.UMAuthListener;
import com.umeng.socialize.UMShareAPI;
import com.umeng.socialize.bean.SHARE_MEDIA;

import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;

public class AccountSetActivity extends BaseActivity implements UpdateInfoContract.View {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.bind_status)
    TextView bindStatus;

    private UpdateInfoPresenter presenter;
    private String uid;

    @Override
    public int layout() {
        return R.layout.activity_account_set;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.account_set)).setNavigationOnClickListener(v ->
                onBackPressed());

        UserData info = PersistentStorage.INSTANCE.getUserInfo();
        if (info == null || TextUtils.isEmpty(info.getUserWx())) {
            bindStatus.setText("未绑定");
        } else {
            bindStatus.setText("已绑定");
        }
        presenter = new UpdateInfoPresenter(this);
    }

    @OnClick({R.id.modify_phone, R.id.bind_wx, R.id.logoff})
    public void OnClick(View view) {
        if (view.getId() == R.id.modify_phone) {
            startActivity(new Intent(this, ModifyPhoneActivity.class));
        } else if (view.getId() == R.id.bind_wx) {
            if ("已绑定".equals(bindStatus.getText().toString().trim())) {
                return;
            }
            UMShareAPI.get(this).getPlatformInfo(this, SHARE_MEDIA.WEIXIN, new UMAuthListener() {

                @Override
                public void onStart(SHARE_MEDIA share_media) {
                }

                @Override
                public void onComplete(SHARE_MEDIA share_media, int i, Map<String, String> data) {
                    uid = data.get("uid");
                    presenter.update(AccountSetActivity.this, null, null, uid);
                }

                @Override
                public void onError(SHARE_MEDIA share_media, int i, Throwable throwable) {
                }

                @Override
                public void onCancel(SHARE_MEDIA share_media, int i) {
                }
            });
        } else if (view.getId() == R.id.logoff) {
            startActivity(new Intent(this, UnRegisterActivity.class));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        UMShareAPI.get(this).onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constant.REQUEST_PHONE && resultCode == RESULT_OK) {
            onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        UMShareAPI.get(this).onSaveInstanceState(outState);
    }

    @Override
    public void updateSuccess() {
        bindStatus.setText("已绑定");
    }

    @Override
    public void updateFail(String msg) {
        ToastUtils.show(this, msg);
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        UMShareAPI.get(this).release();
        super.onDestroy();
    }
}
