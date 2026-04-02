package com.sharker.video.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sharker.R;

/**
 * 加载提示对话框。加载过程中，缓冲过程中会显示。
 */
public class BufferLoadingView extends FrameLayout {
    //加载提示文本框
    private TextView mLoadPercentView;

    public BufferLoadingView(Context context) {
        this(context, null);
    }

    public BufferLoadingView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BufferLoadingView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        LayoutInflater inflater = (LayoutInflater) getContext()
                .getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.view_player_loading, this);
        mLoadPercentView = view.findViewById(R.id.net_speed);
    }

    /**
     * 更新加载进度
     */
    public void updateLoadingPercent(String percent) {
        mLoadPercentView.setText(String.format("正在缓冲，请稍后...\n%s", percent));
    }

}
