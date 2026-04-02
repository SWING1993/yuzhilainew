package com.sharker.ui.user.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.TextUtils;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.sharker.R;
import com.sharker.app.PersistentStorage;
import com.sharker.bean.user.Store;
import com.sharker.util.AppUtil;
import com.sharker.util.StatusBarUtil;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import java.util.ArrayList;
import java.util.List;

public class DataLoginActivity extends AppCompatActivity implements DataAccountBindContract.View {
    private DataAccountBindPresenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_login);
        StatusBarUtil.setTransparent(this);
        StatusBarUtil.setLightMode(this);
        presenter = new DataAccountBindPresenter(this);
        TopBar topBar = findViewById(R.id.top_bar);
        topBar.setTitle("绑定账号")
                .setNavigationOnClickListener(v -> onBackPressed());
        EditText etPhone = findViewById(R.id.et_phone);
        EditText etPsw = findViewById(R.id.et_psw);
        findViewById(R.id.bn_bind).setOnClickListener(v -> {
            String phoneStr = etPhone.getText().toString().trim();
            String pswStr = etPsw.getText().toString().trim();
            if (!AppUtil.isPhone(phoneStr)) {
                ToastUtils.show(this, "请输入格式正确的手机号码");
                return;
            }
            if (TextUtils.isEmpty(pswStr)) {
                ToastUtils.show(this, "请输入当前账号的密码");
                return;
            }
            presenter.bind(DataLoginActivity.this, phoneStr, pswStr);
        });
        presenter.getStoreList(this);
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void getSuccess(String msg) {
        ToastUtils.show(this, msg);
        presenter.getStoreList(this);
    }

    @Override
    public void getFailure(String msg) {
        ToastUtils.show(this, msg);
    }

    @Override
    public void getStoreSuccess(List<Store> data) {
        if (data.isEmpty()) {
            return;
        }
        int lastSelected = PersistentStorage.INSTANCE.getLastStore();
        if (lastSelected == -1 && data.size() > 1) {
            startActivity(new Intent(this, StoreListActivity.class)
                    .putParcelableArrayListExtra("store_list", (ArrayList<? extends Parcelable>) data));
        } else {
            Store selected = getSelected(data, lastSelected);
            if (selected == null) selected = data.get(0);
            startActivity(new Intent(this, StoreDataActivity.class)
                    .putExtra("selected_store", selected)
                    .putParcelableArrayListExtra("store_list", (ArrayList<? extends Parcelable>) data));
        }
        finish();
    }

    private Store getSelected(List<Store> data, int lastStoreId) {
        for (Store item : data) {
            if (item.getShopId() == lastStoreId) {
                return item;
            }
        }
        return null;
    }

    @Override
    public void getStoreFailure(String msg) {

    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}