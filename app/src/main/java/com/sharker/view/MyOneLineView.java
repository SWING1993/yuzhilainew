package com.sharker.view;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.sharker.R;

/**
 * Created by chaohx on 2017/7/20.
 */
public class MyOneLineView extends LinearLayout {
    /**
     * 最左边的Icon
     */
    private ImageView ivLeft;
    /**
     * 中间的文字内容
     */
    private TextView tvText;
    /**
     * 副标题
     */
    private TextView tvSubtitle;

    public MyOneLineView(Context context) {
        this(context, null);
    }

    public MyOneLineView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MyOneLineView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    /**
     * 初始化各个控件
     */
    public void init() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.layout_my_item, this, true);
        ivLeft = view.findViewById(R.id.iv_left);
        tvText = view.findViewById(R.id.tv_text);
        tvSubtitle = view.findViewById(R.id.tv_subtitle);
    }

    public MyOneLineView setText(String title) {
        tvText.setText(title);
        return this;
    }

    public MyOneLineView setTextValue(Typeface value) {
        tvText.setTypeface(value);
        return this;
    }

    public MyOneLineView setTextSize(int size) {
        tvText.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        return this;
    }

    public MyOneLineView setSubText(String title) {
        tvSubtitle.setText(title);
        return this;
    }

    /**
     * 设置左边Icon
     */
    public MyOneLineView setLeftIcon(int iconRes) {
        ivLeft.setImageResource(iconRes);
        return this;
    }
}
