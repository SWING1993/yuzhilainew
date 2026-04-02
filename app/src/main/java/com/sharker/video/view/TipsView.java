package com.sharker.video.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.FrameLayout;

import com.common.view.LoadingView;


/**
 * 提示对话框的管理器。
 * 用于管理{@link ErrorView} ，{@link LoadingView} ，{@link NetChangeView} , {@link ReplayView}等view的显示/隐藏等。
 */

public class TipsView extends FrameLayout {
    //错误提示
    private ErrorView mErrorView = null;
    //重试提示
    private ReplayView mReplayView = null;
    //网络请求加载提示
    private LoadingView mNetLoadingView = null;
    //缓冲加载提示
    private BufferLoadingView mBufferLoadingView = null;
    //网络变化提示
    private NetChangeView mNetChangeView = null;
    //提示点击事件
    private OnTipClickListener mOnTipClickListener = null;

    //网络变化监听事件。
    private final NetChangeView.OnNetChangeClickListener onNetChangeClickListener = new NetChangeView.OnNetChangeClickListener() {
        @Override
        public void onContinuePlay() {
            hideNetChangeTipView();
            if (mOnTipClickListener != null) {
                mOnTipClickListener.onContinuePlay();
            }
        }

        @Override
        public void onStopPlay() {
            hideNetChangeTipView();
            if (mOnTipClickListener != null) {
                mOnTipClickListener.onStopPlay();
            }
        }
    };
    //错误提示的重试点击事件
    private final ErrorView.OnRetryClickListener onRetryClickListener = () -> {
        hideErrorTipView();
        if (mOnTipClickListener != null) {
            mOnTipClickListener.onReplay(false);
        }
    };

    //重播点击事件
    private final ReplayView.OnReplayClickListener onReplayClickListener = () -> {
        hideReplayTipView();
        if (mOnTipClickListener != null) {
            mOnTipClickListener.onReplay(true);
        }
    };

    public TipsView(Context context) {
        super(context);
    }

    public TipsView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public TipsView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * 显示网络变化提示
     */
    public void showNetChangeTipView() {
        hideAll();
        if (mNetChangeView == null) {
            mNetChangeView = new NetChangeView(getContext());
            mNetChangeView.setOnNetChangeClickListener(onNetChangeClickListener);
            addView(mNetChangeView,
                    new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }
        mNetChangeView.setVisibility(VISIBLE);
    }

    /**
     * 显示错误提示
     */
    public void showErrorTipView() {
        hideAll();
        if (mErrorView == null) {
            mErrorView = new ErrorView(getContext());
            mErrorView.setOnRetryClickListener(onRetryClickListener);
            addView(mErrorView,
                    new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }
        mErrorView.setVisibility(VISIBLE);
    }

    /**
     * 显示重播view
     */
    public void showReplayTipView() {
        hideAll();
        if (mReplayView == null) {
            mReplayView = new ReplayView(getContext());
            mReplayView.setOnReplayClickListener(onReplayClickListener);
            addView(mReplayView,
                    new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }
        mReplayView.setVisibility(VISIBLE);
    }

    /**
     * 显示缓冲加载view
     */
    public void showBufferLoadingTipView() {
        hideAll();
        if (mBufferLoadingView == null) {
            mBufferLoadingView = new BufferLoadingView(getContext());
            LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            params.gravity = Gravity.CENTER;
            addView(mBufferLoadingView, params);
        }
        mBufferLoadingView.setVisibility(VISIBLE);
    }

    /**
     * 更新缓冲加载的进度
     *
     * @param percent 进度百分比
     */
    public void updateLoadingPercent(String percent) {
        showBufferLoadingTipView();
        mBufferLoadingView.updateLoadingPercent(percent);
    }

    /**
     * 显示网络加载view
     */
    public void showNetLoadingTipView() {
        hideAll();
        if (mNetLoadingView == null) {
            mNetLoadingView = new LoadingView(getContext());
            LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            params.gravity = Gravity.CENTER;
            addView(mNetLoadingView, params);
        }
        mNetLoadingView.setVisibility(VISIBLE);
    }

    /**
     * 隐藏所有的tip
     */
    public void hideAll() {
        hideNetChangeTipView();
        hideErrorTipView();
        hideReplayTipView();
        hideNetLoadingTipView();
        hideBufferLoadingTipView();
    }

    /**
     * 隐藏缓冲加载的tip
     */
    public void hideBufferLoadingTipView() {
        if (mBufferLoadingView != null && mBufferLoadingView.getVisibility() == VISIBLE) {
            mBufferLoadingView.setVisibility(GONE);
        }
    }

    /**
     * 隐藏网络加载的tip
     */
    public void hideNetLoadingTipView() {
        if (mNetLoadingView != null && mNetLoadingView.getVisibility() == VISIBLE) {
            mNetLoadingView.setVisibility(GONE);
        }
    }


    /**
     * 隐藏重播的tip
     */
    public void hideReplayTipView() {
        if (mReplayView != null && mReplayView.getVisibility() == VISIBLE) {
            mReplayView.setVisibility(GONE);
        }
    }

    /**
     * 隐藏网络变化的tip
     */
    public void hideNetChangeTipView() {
        if (mNetChangeView != null && mNetChangeView.getVisibility() == VISIBLE) {
            mNetChangeView.setVisibility(GONE);
        }
    }

    /**
     * 隐藏错误的tip
     */
    public void hideErrorTipView() {
        if (mErrorView != null && mErrorView.getVisibility() == VISIBLE) {
            mErrorView.setVisibility(GONE);
        }
    }

    /**
     * 提示view中的点击操作
     */
    public interface OnTipClickListener {
        /**
         * 继续播放
         */
        void onContinuePlay();

        /**
         * 停止播放
         */
        void onStopPlay();

        /**
         * 重新播放
         *
         * @param reset 是否重新开始
         */
        void onReplay(boolean reset);

    }

    /**
     * 设置提示view中的点击操作 监听
     *
     * @param l 监听事件
     */
    public void setOnTipClickListener(OnTipClickListener l) {
        mOnTipClickListener = l;
    }
}
