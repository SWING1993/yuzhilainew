package com.sharker.base;

import android.os.Bundle;

import androidx.annotation.LayoutRes;
import androidx.annotation.MainThread;
import androidx.appcompat.app.AppCompatActivity;

import com.sharker.util.StatusBarUtil;

import butterknife.ButterKnife;
import butterknife.Unbinder;

/**
 * Created by Wanghg
 * on 2019/6/13
 */
public abstract class BaseActivity extends AppCompatActivity {
    private Unbinder unbinder;

    @MainThread
    @LayoutRes
    public abstract int layout();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (layout() != 0) {
            setContentView(layout());
            unbinder = ButterKnife.bind(this);
        }
        setStatusBar();
        init();
    }

    protected void setStatusBar() {
        StatusBarUtil.setTransparent(this);
        StatusBarUtil.setLightMode(this);
    }

    @MainThread
    protected abstract void init();

    public void showLoading() {
    }

    public void dismissLoading() {
    }

    @Override
    protected void onDestroy() {
        if (unbinder != null) {
            unbinder.unbind();
        }
        dismissLoading();
        super.onDestroy();
    }
}
