package com.sharker.video.controller;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.view.View;
import android.view.animation.Animation;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.sharker.R;
import com.sharker.app.PersistentStorage;
import com.sharker.image.loader.GlideBlurTransformation;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.DensityUtils;
import com.sharker.util.ToastUtils;
import com.sharker.video.BaseController;
import com.sharker.video.view.LiveControlView;
import com.sharker.video.view.MyDanmakuView;
import com.sharker.video.view.TipsView;

import xyz.doikki.videoplayer.player.VideoView;
import xyz.doikki.videoplayer.player.VideoViewManager;

public class LiveController extends BaseController implements View.OnClickListener, SeekBar.OnSeekBarChangeListener {
    private ImageView thumb;
    private ImageButton lock;
    private ImageButton ibStart;
    private ImageButton ibBack;
    private LiveControlView controlView;
    private MyDanmakuView danmakuView;
    //正在拖拽SeekBar
    private boolean mIsDragging;
    private boolean isLive;
    private OnLiveCallback mOnLiveCallback;

    public LiveController(@NonNull Context context) {
        super(context);
        findView();
        initEvent();
    }

    private void findView() {
        thumb = findViewById(R.id.thumb);
        lock = findViewById(R.id.lock);
        ibStart = findViewById(R.id.ib_start);
        ibBack = findViewById(R.id.ib_back);
        tipsView = findViewById(R.id.tip_view);
        controlView = findViewById(R.id.control_view);
    }

    private void initEvent() {
        lock.setOnClickListener(this);
        ibStart.setOnClickListener(this);
        ibBack.setOnClickListener(this);
        controlView.setOnControlViewClickListener(new LiveControlView.OnControlViewClickListener() {
            @Override
            public void onEnlarge() {
                startFullScreen();
            }

            @Override
            public void onShare() {
                if (mOnLiveCallback != null) {
                    mOnLiveCallback.toShare();
                }
            }

            @Override
            public void onAudio() {
                if (mOnLiveCallback != null) {
                    mOnLiveCallback.toAudio();
                }
            }

            @Override
            public void onShowInputView() {
                hide();
                if (mOnLiveCallback != null) {
                    mOnLiveCallback.onShowInput();
                }
            }

            @Override
            public void onToggleShowDanmu() {
                boolean current = shouldShow();
                setShow(!current);
                controlView.setShowDanmuku(!current);
            }
        });
        tipsView.setOnTipClickListener(new TipsView.OnTipClickListener() {
            @Override
            public void onContinuePlay() {
                VideoViewManager.instance().setPlayOnMobileNetwork(true);
                mControlWrapper.start();
            }

            @Override
            public void onStopPlay() {
                closeByFinish();
            }

            @Override
            public void onReplay(boolean reset) {
                mControlWrapper.replay(reset);
            }
        });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.layout_live_controller;
    }

    @Override
    protected void onLockStateChanged(boolean isLocked) {
        if (isLocked) {
            if (!isLive) ibStart.setVisibility(GONE);
            controlView.hide(null, false);
            lock.setSelected(true);
            Toast.makeText(getContext(), R.string.player_locked, Toast.LENGTH_SHORT).show();
        } else {
            if (!isLive) ibStart.setVisibility(VISIBLE);
            controlView.show(null);
            lock.setSelected(false);
            Toast.makeText(getContext(), R.string.player_unlocked, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onVisibilityChanged(boolean isVisible, Animation anim) {
        if (mControlWrapper.isFullScreen()) {
            lock.setVisibility(isVisible ? VISIBLE : GONE);
            if (anim != null) {
                lock.startAnimation(anim);
            }
        }
        if (!isLocked()) {
            if (isVisible) {
                if (playState != VideoView.STATE_BUFFERING && !isLive) {
                    ibStart.setVisibility(VISIBLE);
                    if (anim != null) {
                        ibStart.startAnimation(anim);
                    }
                }
                controlView.show(anim);
            } else {
                if (!isLive && ibStart.getVisibility() == VISIBLE) {
                    ibStart.setVisibility(GONE);
                    if (anim != null) {
                        ibStart.startAnimation(anim);
                    }
                }
                controlView.hide(anim, false);
            }
        }
    }

    @Override
    protected void onPlayerStateChanged(int playerState) {
        super.onPlayerStateChanged(playerState);
        if (playerState == VideoView.PLAYER_NORMAL) {
            lock.setVisibility(GONE);
            controlView.toggleWidgetByFull(true);
        } else if (playerState == VideoView.PLAYER_FULL_SCREEN) {
            lock.setVisibility(isShowing() ? VISIBLE : GONE);
            controlView.toggleWidgetByFull(false);
        }

        adapterCutout();
    }

    /**
     * 适配刘海屏
     */
    private void adapterCutout() {
        if (mActivity != null && hasCutout()) {
            int orientation = mActivity.getRequestedOrientation();
            controlView.adapterCutout(orientation, getCutoutHeight());
            int backMargin = DensityUtils.dp2px(getContext(), 12);
            if (orientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE || orientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE) {
                backMargin += getCutoutHeight();
                FrameLayout.LayoutParams lockParam = (LayoutParams) lock.getLayoutParams();
                lockParam.setMarginEnd(DensityUtils.dp2px(getContext(), 24) + getCutoutHeight());
            }
            FrameLayout.LayoutParams backParam = (LayoutParams) ibBack.getLayoutParams();
            backParam.setMarginStart(backMargin);
        }
    }

    @Override
    protected void onPlayStateChanged(int playState) {
        super.onPlayStateChanged(playState);
        switch (playState) {
            case VideoView.STATE_IDLE:
                //播放器release后进入此状态
                thumb.setVisibility(VISIBLE);
                if (!isLive) {
                    controlView.updateSeekBar(0, 0, 0);
                }
                controlView.hide(null, true);
                if (!isLive) ibStart.setVisibility(GONE);
                lock.setSelected(false);
                if (danmakuView != null) {
                    danmakuView.release();
                }
                break;
            case VideoView.STATE_START_ABORT:
                controlView.hide(null, true);
                if (!isLive) ibStart.setVisibility(GONE);
                lock.setSelected(false);
                lock.setVisibility(GONE);
                break;
            case VideoView.STATE_PREPARING:
                //播放器replay后进入此状态
                thumb.setVisibility(VISIBLE);
                controlView.hide(null, true);
                if (!isLive) ibStart.setVisibility(GONE);
                lock.setVisibility(GONE);
                break;
            case VideoView.STATE_PREPARED:
//                thumb.setVisibility(GONE);
                break;
            case VideoView.STATE_PLAYING:
                thumb.setVisibility(GONE);
                if (!isLive) ibStart.setImageResource(R.drawable.video_pause_click_selector);
                if (!isLive) {
                    mControlWrapper.startProgress();
                }
                if (mControlWrapper.isShowing()) {
                    controlView.show(null);
                } else {
                    controlView.hide(null, false);
                }
                if (danmakuView != null) {
                    danmakuView.startPrepare();
                }
                break;
            case VideoView.STATE_PAUSED:
                if (!isLive) ibStart.setImageResource(R.drawable.video_play_click_selector);
                break;
            case VideoView.STATE_BUFFERING:
                if (!isLive) ibStart.setVisibility(GONE);
                break;
            case VideoView.STATE_BUFFERED:
                if (mControlWrapper.isShowing()) {
                    if (!isLive) ibStart.setVisibility(VISIBLE);
                }
                break;
            case VideoView.STATE_ERROR:
                if (!isLive) ibStart.setVisibility(GONE);
                thumb.setVisibility(VISIBLE);
                controlView.hide(null, true);
                lock.setSelected(false);
                lock.setVisibility(GONE);
                break;
            case VideoView.STATE_PLAYBACK_COMPLETED:
                if (!isLive) {
                    controlView.updateSeekBar(0, 0, 0);
                }
                controlView.hide(null, true);
                thumb.setVisibility(VISIBLE);
                lock.setVisibility(GONE);
                lock.setSelected(false);
                if (!isLive) ibStart.setVisibility(GONE);
                if (mOnLiveCallback != null) {
                    mOnLiveCallback.onCompleted();
                }
                break;
        }
    }

    @Override
    public void setProgress(int duration, int position) {
        if (!mIsDragging && !isLive) {
            controlView.updateSeekBar(duration, position, mControlWrapper.getBufferedPercentage());
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        mIsDragging = true;
        mControlWrapper.stopProgress();
        mControlWrapper.stopFadeOut();
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        long duration = mControlWrapper.getDuration();
        long newPosition = (duration * seekBar.getProgress()) / seekBar.getMax();
        mControlWrapper.seekTo((int) newPosition);
        mIsDragging = false;
        mControlWrapper.startProgress();
        mControlWrapper.startFadeOut();
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (fromUser) {
            long duration = mControlWrapper.getDuration();
            long newPosition = (duration * progress) / seekBar.getMax();
            controlView.updateProgress(newPosition);
        }
    }

    public void setPlayType(boolean isLive) {
        this.isLive = isLive;
        setCanChangePosition(!isLive);
        controlView.setBottomInfoBar(isLive);
        if (isLive) {
            danmakuView = new MyDanmakuView(getContext());
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
            params.setMargins(0, DensityUtils.dp2px(getContext(), 50f), 0, DensityUtils.dp2px(getContext(), 100f));
            addView(danmakuView, params);
            controlView.setShowDanmuku(shouldShow());
        } else {
            controlView.setOnSeekBarChangeListener(this);
        }
    }

    public void setThumb(String url) {
        if (mControlWrapper.isShowing()) {
            if (!isLive) ibStart.setVisibility(VISIBLE);
        }
        thumb.setVisibility(VISIBLE);
        new ImageLoaderImpl().loadImage(getContext(), url, new ImageLoaderOptions.Builder().placeholder(R.mipmap.icon_default_banner).error(R.mipmap.icon_default_banner).build()).into(thumb);
        Glide.with(getContext()).load(url).transform(new GlideBlurTransformation(getContext(), 10f)).into(thumb);
    }

    public void setTitle(String title) {
        controlView.setTitle(title);
    }

    public void setNum(int num) {
        if (isLive) {
            controlView.setNum(num);
        }
    }

    public void add(String text, int role) {
        if (danmakuView != null && shouldShow()) {
            danmakuView.addDanmaku(text, role);
        }
    }

    /**
     * 关闭播放器，退出播放页
     */
    private void closeByFinish() {
        if (getContext() instanceof Activity) {
            ((Activity) getContext()).finish();
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.ib_start:
                togglePlay();
                break;
            case R.id.ib_back:
                if (isLocked()) {
                    ToastUtils.show(getContext(), "请先解锁屏幕");
                    return;
                }
                if (mControlWrapper.isFullScreen()) {
                    stopFullScreen();
                } else {
                    closeByFinish();
                }
                break;
            case R.id.lock:
                mControlWrapper.toggleLockState();
                break;
        }
    }

    public interface OnLiveCallback {

        void toShare();

        void onShowInput();

        void toAudio();

        /**
         * 当前课程播放结束
         */
        void onCompleted();

    }

    public void setOnLiveCallback(OnLiveCallback mOnLiveCallback) {
        this.mOnLiveCallback = mOnLiveCallback;
    }

    public boolean shouldShow() {
        return PersistentStorage.INSTANCE.getDanmuShow() && mControlWrapper.isFullScreen();
    }

    private void setShow(boolean isShow) {
        PersistentStorage.INSTANCE.setDanmuShow(isShow);
    }
}
