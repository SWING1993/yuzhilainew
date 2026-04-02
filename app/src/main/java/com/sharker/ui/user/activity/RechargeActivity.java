package com.sharker.ui.user.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.widget.TopBar;

import butterknife.BindView;
import butterknife.ButterKnife;

public class RechargeActivity extends BaseActivity {
    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tv_account)
    TextView tvAccount;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.bn_sure)
    Button bnSure;


    @Override
    public int layout() {
        return R.layout.activity_recharge;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.my_account)).setNavigationOnClickListener(v ->
                onBackPressed());
    }


}