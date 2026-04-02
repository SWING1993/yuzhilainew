package com.sharker.bean.other;

import android.view.View;

import androidx.annotation.DrawableRes;

public class ShareBean {
    private final String title;
    private @DrawableRes
    final int drawable;
    private final View.OnClickListener onClickListener;

    public ShareBean(String title, int drawable, View.OnClickListener onClickListener) {
        this.title = title;
        this.drawable = drawable;
        this.onClickListener = onClickListener;
    }

    public String getTitle() {
        return title;
    }

    public int getDrawable() {
        return drawable;
    }

    public View.OnClickListener getOnClickListener() {
        return onClickListener;
    }
}
