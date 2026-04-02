package com.sharker.bean.other;

import android.view.View;

import androidx.annotation.DrawableRes;

public class UserItemEntity {
    private String title;
    @DrawableRes
    private int drawable;
    private String subtitle;
    private boolean isDivider;
    private View.OnClickListener onClickListener;

    public UserItemEntity(String title, int drawable,boolean isDivider, View.OnClickListener onClickListener) {
        this.title = title;
        this.drawable = drawable;
        this.isDivider=isDivider;
        this.onClickListener = onClickListener;
    }

    public String getTitle() {
        return title;
    }

    public int getDrawable() {
        return drawable;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public View.OnClickListener getOnClickListener() {
        return onClickListener;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDrawable(int drawable) {
        this.drawable = drawable;
    }

    public boolean isDivider() {
        return isDivider;
    }

    public void setDivider(boolean divider) {
        isDivider = divider;
    }

    public void setOnClickListener(View.OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }
}
