package com.sharker.video.controller;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.view.View;
import android.view.animation.Animation;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.sharker.R;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.DensityUtils;
import com.sharker.util.ToastUtils;
import com.sharker.video.BaseController;
import com.sharker.video.view.ExtendView;
import com.sharker.video.view.TipsView;
import com.sharker.video.view.VodControlView;
import com.sharker.voice.SpeedValue;
import com.sharker.voice.TimerValue;

import xyz.doikki.videoplayer.player.VideoView;
import xyz.doikki.videoplayer.player.VideoViewManager;

public class VodController extends BaseController implements View.OnClickListener,
        SeekBar.OnSeekBarChangeListener {
    private ImageView thumb;
    private ImageButton lock;
    private ImageButton ibStart;
    private ImageButton ibBack;
    private VodControlView controlView;
    private ExtendView extendView;
    //正在拖拽SeekBar
    private boolean mIsDragging;
    //是否在结束后退出或关闭（用于定时播放）
    private boolean mIsCloseWhenCompleted;
    @SpeedValue
    private int speed = SpeedValue.Normal;
    @TimerValue
    private int timing = TimerValue.CLOSE;
    private OnVodCallback onVodCallback;
    private boolean isNotFirst;

    public VodController(@NonNull Context context) {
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
        extendView = findViewById(R.id.extend_view);
    }

    private void initEvent() {
        ibStart.setOnClickListener(this);
        lock.setOnClickListener(this);
        ibBack.setOnClickListener(this);
        controlView.setOnSeekBarChangeListener(this);
        controlView.setOnControlViewClickListener(new VodControlView.OnControlViewClickListener() {
            @Override
            public void onEnlarge() {
                startFullScreen();
            }

//            @Override
//            public void onScreenCost() {
//                stopFullScreen();
//                if (onVodCallback != null) {
//                    onVodCallback.screenCost();
//                }
//            }

            @Override
            public void onAudio() {
                if (onVodCallback != null) {
                    onVodCallback.toAudio();
                }
            }

            @Override
            public void onShare() {
                if (onVodCallback != null) {
                    onVodCallback.toShare();
                }
            }

            @Override
            public void onMore() {
                hide();
                extendView.showMoreChoiceView(mControlWrapper.isFullScreen() ?
                        Configuration.ORIENTATION_LANDSCAPE :
                        Configuration.ORIENTATION_PORTRAIT, speed, timing);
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
        extendView.setOnExtendClickListener(new ExtendView.OnExtendClickListener() {

            @Override
            public void updateSpeed(int value) {
                VodController.this.setSpeed(value);
                extendView.hideMoreChoiceView();
            }

            @Override
            public void updateTiming(int value) {
                VodController.this.setTime(value);
                extendView.hideMoreChoiceView();
            }

            @Override
            public void toBack() {
                closeByFinish();
            }
        });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.layout_vod_controller;
    }

    @Override
    protected void onLockStateChanged(boolean isLocked) {
        if (isLocked) {
            ibStart.setVisibility(GONE);
            controlView.hide(null, false);
            lock.setSelected(true);
            Toast.makeText(getContext(), R.string.player_locked, Toast.LENGTH_SHORT).show();
        } else {
            ibStart.setVisibility(VISIBLE);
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
                if (playState != VideoView.STATE_BUFFERING) {
                    ibStart.setVisibility(VISIBLE);
                    if (anim != null) {
                        ibStart.startAnimation(anim);
                    }
                }
                controlView.show(anim);
            } else {
                ibStart.setVisibility(GONE);
                if (anim != null) {
                    ibStart.startAnimation(anim);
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
            ibBack.setVisibility(GONE);
            controlView.toggleWidgetByFull(true);
        } else if (playerState == VideoView.PLAYER_FULL_SCREEN) {
            lock.setVisibility(isShowing() ? VISIBLE : GONE);
            ibBack.setVisibility(VISIBLE);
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
            if (orientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    || orientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE) {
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
                speed = SpeedValue.Normal;
                mIsCloseWhenCompleted = false;
                thumb.setVisibility(VISIBLE);
                controlView.updateSeekBar(0, 0, 0);
                controlView.hide(null, true);
                extendView.restoreMoreView(speed, timing);
                extendView.hideAll();
                ibStart.setVisibility(GONE);
                lock.setSelected(false);
                break;
            case VideoView.STATE_START_ABORT:
                controlView.hide(null, true);
                ibStart.setVisibility(GONE);
                lock.setSelected(false);
                lock.setVisibility(GONE);
                break;
            case VideoView.STATE_PREPARING:
                //播放器replay后进入此状态
                mIsCloseWhenCompleted = false;
                controlView.hide(null, true);
                ibStart.setVisibility(GONE);
                lock.setVisibility(GONE);
                break;
            case VideoView.STATE_PREPARED:
                isNotFirst = true;
//                thumb.setVisibility(GONE);
                break;
            case VideoView.STATE_PLAYING:
                thumb.setVisibility(GONE);
                ibStart.setImageResource(R.drawable.video_pause_click_selector);
                if (mControlWrapper.isShowing()) {
                    controlView.show(null);
                } else {
                    controlView.hide(null, false);
                }
                mControlWrapper.startProgress();
                break;
            case VideoView.STATE_PAUSED:
                ibStart.setImageResource(R.drawable.video_play_click_selector);
                break;
            case VideoView.STATE_BUFFERING:
                ibStart.setVisibility(GONE);
                break;
            case VideoView.STATE_BUFFERED:
                if (mControlWrapper.isShowing()) {
                    ibStart.setVisibility(VISIBLE);
                }
                break;
            case VideoView.STATE_ERROR:
                mIsCloseWhenCompleted = false;
                removeCallbacks(mDelayClose);
                ibStart.setVisibility(GONE);
                thumb.setVisibility(VISIBLE);
                controlView.hide(null, true);
                extendView.hideAll();
                lock.setSelected(false);
                lock.setVisibility(GONE);
                break;
            case VideoView.STATE_PLAYBACK_COMPLETED:
                if (mIsCloseWhenCompleted) {
                    mIsCloseWhenCompleted = false;
                    removeCallbacks(mDelayClose);
                    post(mDelayClose);
                    return;
                }
                controlView.updateSeekBar(0, 0, 0);
                controlView.hide(null, true);
                extendView.hideAll();
                thumb.setVisibility(VISIBLE);
                lock.setVisibility(GONE);
                lock.setSelected(false);
                ibStart.setVisibility(GONE);
                if (onVodCallback != null) {
                    onVodCallback.onCompleted();
                }
                break;
        }
    }

    @Override
    public void setProgress(int duration, int position) {
        if (!mIsDragging) {
            controlView.updateSeekBar(duration, position, mControlWrapper.getBufferedPercentage());
            if (onVodCallback != null) {
                onVodCallback.onProgressChanged(duration, position);
            }
        }
    }

    public void setVisibilityTeach() {
        ImageButton ibVoice = controlView.ibVoice;
        ImageButton ibShare = controlView.ibShare;
        ibShare.setVisibility(GONE);
        ibVoice.setVisibility(GONE);

    }
    public void setVisibilityBack() {
        ImageButton ibVoice = controlView.ibVoice;
        ibBack.setVisibility(GONE);
        ibVoice.setVisibility(GONE);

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

    public void setThumb(String url) {
        ibStart.setVisibility(VISIBLE);
        thumb.setVisibility(VISIBLE);
        new ImageLoaderImpl()
                .loadImage(getContext(), url,
                        new ImageLoaderOptions.Builder()
                                .placeholder(R.mipmap.icon_default_banner)
                                .error(R.mipmap.icon_default_banner)
                                .build())
                .into(thumb);
    }

    public void setTitle(String title) {
        controlView.setTitle(title);
    }

    public void showScreenCost() {
        extendView.showScreenCostView();
    }

    public void setOnVodCallback(OnVodCallback onVodCallback) {
        this.onVodCallback = onVodCallback;
    }

    /**
     * 设置播放倍速
     *
     * @param speed 想要设置的倍速值
     *              Must be one of: {@link SpeedValue},{@link SpeedValue#Half} ,
     *              {@link SpeedValue#Normal}, {@link SpeedValue#OneQuartern},
     *              {@link SpeedValue#OneHalf}, {@link SpeedValue#Twice}
     */
    public void setSpeed(@SpeedValue int speed) {
        this.speed = speed;
        switch (speed) {
            case SpeedValue.Half:
                mControlWrapper.setSpeed(0.5f);
                break;
            case SpeedValue.Normal:
            default:
                mControlWrapper.setSpeed(1f);
                break;
            case SpeedValue.OneQuartern:
                mControlWrapper.setSpeed(1.25f);
                break;
            case SpeedValue.OneHalf:
                mControlWrapper.setSpeed(1.5f);
                break;
            case SpeedValue.Twice:
                mControlWrapper.setSpeed(2f);
                break;
        }
    }

    /**
     * 设置定时时间
     *
     * @param time {@link TimerValue}
     */
    public void setTime(@TimerValue int time) {
        this.timing = time;
        mIsCloseWhenCompleted = false;
        removeCallbacks(mDelayClose);
        switch (time) {
            case TimerValue.CLOSE:
                return;
            case TimerValue.COMPLETE:
                mIsCloseWhenCompleted = true;
                break;
            case TimerValue.THIRTY:
                postDelayed(mDelayClose, 30 * 60 * 1000L);
                break;
            case TimerValue.SIXTY:
                postDelayed(mDelayClose, 60 * 60 * 1000L);
                break;
        }
    }

    /**
     * 定时退出页面或关闭播放器
     */
    protected final Runnable mDelayClose = this::closeByFinish;

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(mDelayClose);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.ib_start:
                if (isNotFirst) {
                    togglePlay();
                } else if (onVodCallback != null) {
                    onVodCallback.startLastRecord();
                }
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

    /**
     * 关闭播放器，退出播放页
     */
    private void closeByFinish() {
        if (getContext() instanceof Activity) {
            ((Activity) getContext()).finish();
        }
    }

    public interface OnVodCallback {

        /**
         * 播放上次播放的课程
         */
        void startLastRecord();

//        void screenCost();

        void toAudio();

        void toShare();

        /**
         * 当前课程播放结束
         */
        void onCompleted();

        /**
         * 播放进度回调
         *
         * @param duration 视频总时长
         * @param position 当前播放进度
         */
        void onProgressChanged(int duration, int position);
    }
}
