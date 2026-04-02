package com.sharker.video.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.sharker.R;

public class ScreenCostView extends LinearLayout {
    private OnScreenCostClickListener mOnScreenCostClickListener;

    public ScreenCostView(@NonNull Context context) {
        this(context, null);
    }

    public ScreenCostView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ScreenCostView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    private void initView(Context context) {
        LayoutInflater.from(context).inflate(R.layout.layout_screen_cost, this);

        findViewById(R.id.tv_exit).setOnClickListener(v -> {
            if (mOnScreenCostClickListener != null) {
                mOnScreenCostClickListener.hide();
            }
        });
        findViewById(R.id.ib_navigation).setOnClickListener(v -> {
            if (mOnScreenCostClickListener != null) {
                mOnScreenCostClickListener.finish();
            }
        });
    }

    public interface OnScreenCostClickListener {

        void hide();

        void finish();
    }

    public void setOnScreenCostClickListener(OnScreenCostClickListener l) {
        this.mOnScreenCostClickListener = l;
    }
}
