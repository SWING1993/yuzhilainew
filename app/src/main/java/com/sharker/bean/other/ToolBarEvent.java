package com.sharker.bean.other;

import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * @description:
 * @author: 79120
 * @date :   2020/10/12 10:00
 */
public class ToolBarEvent {
    private final String text;
    private final Drawable drawable;
    private final View.OnClickListener listener;

    public ToolBarEvent(String text, Drawable drawable, View.OnClickListener listener) {
        this.text = text;
        this.drawable = drawable;
        this.listener = listener;
    }

    public String getText() {
        return text;
    }

    public Drawable getDrawable() {
        return drawable;
    }

    public View.OnClickListener getListener() {
        return listener;
    }
}
