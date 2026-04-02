package com.sharker.video;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.sharker.R;
import com.sharker.util.AppUtil;
import com.sharker.video.view.TipsView;

import xyz.doikki.videoplayer.controller.GestureVideoController;
import xyz.doikki.videoplayer.player.VideoView;


public abstract class BaseController extends GestureVideoController {
    private final static long TIMEOUT = 5000;
    //网络状态监听
//    private NetWatchdog mNetWatchdog;
    public TipsView tipsView;
    public int playState;

    public BaseController(@NonNull Context context) {
        super(context);
    }

    public BaseController(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public BaseController(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void initView() {
        super.initView();
//        mNetWatchdog = new NetWatchdog(getContext());
//        mNetWatchdog.setNetConnectedListener(new MyNetConnectedListener(this));
//        mNetWatchdog.startWatch();
    }

    @Override
    protected void onPlayStateChanged(int playState) {
        super.onPlayStateChanged(playState);
        switch (playState) {
            case VideoView.STATE_IDLE:
                tipsView.hideAll();
                break;
            case VideoView.STATE_START_ABORT:
                tipsView.showNetChangeTipView();
                break;
            case VideoView.STATE_PREPARING:
                tipsView.showNetLoadingTipView();
                break;
            case VideoView.STATE_PREPARED:
                tipsView.hideNetLoadingTipView();
                break;
            case VideoView.STATE_BUFFERING:
                tipsView.updateLoadingPercent(AppUtil.getTextSpeed(mControlWrapper.getTcpSpeed()));
//                removeCallbacks(cacheBufferRunnable);
//                post(cacheBufferRunnable);
//                removeCallbacks(timeoutRunnable);
//                setTag(R.id.video_buffer_time, System.currentTimeMillis());
//                postDelayed(timeoutRunnable, TIMEOUT);
                break;
            case VideoView.STATE_BUFFERED:
//                removeCallbacks(cacheBufferRunnable);
                tipsView.hideBufferLoadingTipView();
//                Object o = getTag(R.id.video_buffer_time);
//                if (o != null && (System.currentTimeMillis() - (Long) o) < TIMEOUT) {
//                    removeCallbacks(timeoutRunnable);
//                }
                break;
            case VideoView.STATE_ERROR:
//                removeCallbacks(cacheBufferRunnable);
                tipsView.showErrorTipView();
                break;
            case VideoView.STATE_PLAYBACK_COMPLETED:
                tipsView.showReplayTipView();
                break;
        }
    }

    /**
     * 超时 {@link #TIMEOUT} 后隐藏loading,取消定时更新网速显示并重连
     */
//    private Runnable timeoutRunnable = new Runnable() {
//        @Override
//        public void run() {
//            if (tipsView != null) {
//                tipsView.hideAll();
//            }
//            removeCallbacks(cacheBufferRunnable);
//            mControlWrapper.replay(false);
//        }
//    };
//
//    private Runnable cacheBufferRunnable = new Runnable() {
//        @Override
//        public void run() {
//            tipsView.updateLoadingPercent(AppUtil.getTextSpeed(mControlWrapper.getTcpSpeed()));
//            postDelayed(this, 500);
//        }
//    };

    /**
     * 断网/连网监听
     */
//    private static class MyNetConnectedListener implements NetWatchdog.NetConnectedListener {
//
//        private WeakReference<BaseController> viewWeakReference;
//
//        public MyNetConnectedListener(BaseController videoController) {
//            viewWeakReference = new WeakReference<>(videoController);
//        }
//
//        @Override
//        public void onReNetConnected(boolean isReconnect) {
//            BaseController videoController = viewWeakReference.get();
//            if (videoController != null) {
//                videoController.onReNetConnected(isReconnect);
//            }
//        }
//
//        @Override
//        public void onNetUnConnected() {
//            BaseController videoController = viewWeakReference.get();
//            if (videoController != null) {
//                videoController.onNetUnConnected();
//            }
//        }
//    }
//
//    protected void onNetUnConnected() {
//        ToastUtils.show(getContext(), "网络已断开");
//    }
//
//    protected void onReNetConnected(boolean isReconnect) {
//        if (isReconnect) {
//            ToastUtils.show(getContext(), "网络已连接");
//            if (playState == VideoView.STATE_BUFFERING) {
//                removeCallbacks(cacheBufferRunnable);
//                removeCallbacks(timeoutRunnable);
//                mControlWrapper.replay(false);
//            }
//        }
//    }
//
//    @Override
//    protected void onDetachedFromWindow() {
//        super.onDetachedFromWindow();
//        mNetWatchdog.stopWatch();
//        removeCallbacks(timeoutRunnable);
//        removeCallbacks(cacheBufferRunnable);
//    }
    @Override
    public boolean onBackPressed() {
        if (isLocked()) {
            show();
            Toast.makeText(getContext(), R.string.player_lock_tip, Toast.LENGTH_SHORT).show();
            return true;
        }
        if (mControlWrapper.isFullScreen()) {
            return stopFullScreen();
        }
        return super.onBackPressed();
    }

    @Override
    public boolean onDoubleTap(MotionEvent e) {
        return true;
    }
}
