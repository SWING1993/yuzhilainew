package com.sharker.video.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RelativeLayout;

import com.sharker.R;


/**
 * 网络变化提示对话框。当网络由wifi变为4g的时候会显示。
 */
public class NetChangeView extends RelativeLayout {
    //界面上的操作按钮事件监听
    private OnNetChangeClickListener mOnNetChangeClickListener = null;

    public NetChangeView(Context context) {
        this(context, null);
    }

    public NetChangeView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public NetChangeView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        LayoutInflater inflater = (LayoutInflater) getContext()
                .getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.view_player_netchange, this);

        //继续播放的点击事件
        view.findViewById(R.id.continue_play).setOnClickListener(v -> {
            if (mOnNetChangeClickListener != null) {
                mOnNetChangeClickListener.onContinuePlay();
            }
        });

        //停止播放的点击事件
        view.findViewById(R.id.stop_play).setOnClickListener(v -> {
            if (mOnNetChangeClickListener != null) {
                mOnNetChangeClickListener.onStopPlay();
            }
        });
    }

    /**
     * 界面中的点击事件
     */
    public interface OnNetChangeClickListener {
        /**
         * 继续播放
         */
        void onContinuePlay();

        /**
         * 停止播放
         */
        void onStopPlay();
    }

    /**
     * 设置界面的点击监听
     *
     * @param l 点击监听
     */
    public void setOnNetChangeClickListener(OnNetChangeClickListener l) {
        mOnNetChangeClickListener = l;
    }

}
