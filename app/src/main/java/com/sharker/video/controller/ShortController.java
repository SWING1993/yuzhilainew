package com.sharker.video.controller;

import android.app.Activity;
import android.content.Context;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.sharker.R;
import com.sharker.util.AppUtil;
import com.sharker.video.BaseController;
import com.sharker.video.view.TipsView;

import xyz.doikki.videoplayer.player.VideoView;
import xyz.doikki.videoplayer.player.VideoViewManager;

public class ShortController extends BaseController implements SeekBar.OnSeekBarChangeListener {
    private ImageView thumb;
    private ImageButton ibStart;
    private TextView currTime;
    private SeekBar seekBar;
    private TextView totalTime;
    private LinearLayout botContainer;
    private ProgressBar bottomProgress;
    //正在拖拽SeekBar
    private boolean mIsDragging;

    public ShortController(@NonNull Context context) {
        super(context);
        findView();
    }

    private void findView() {
        thumb = findViewById(R.id.thumb);
        ibStart = findViewById(R.id.ib_start);
        tipsView = findViewById(R.id.tip_view);
        currTime = findViewById(R.id.curr_time);
        seekBar = findViewById(R.id.seekBar);
        totalTime = findViewById(R.id.total_time);
        botContainer = findViewById(R.id.bot_container);
        bottomProgress = findViewById(R.id.bottom_progress);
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
        seekBar.setOnSeekBarChangeListener(this);
        ibStart.setOnClickListener(v -> togglePlay());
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
    protected int getLayoutId() {
        return R.layout.layout_short_controller;
    }

    @Override
    protected void onVisibilityChanged(boolean isVisible, Animation anim) {
        if (!isLocked()) {
            if (isVisible) {
                if (playState != VideoView.STATE_BUFFERING) {
                    ibStart.setVisibility(VISIBLE);
                    if (anim != null) {
                        ibStart.startAnimation(anim);
                    }
                }
                botContainer.setVisibility(VISIBLE);
                if (anim != null) {
                    botContainer.startAnimation(anim);
                }
                bottomProgress.setVisibility(GONE);
            } else {
                ibStart.setVisibility(GONE);
                botContainer.setVisibility(GONE);
                if (anim != null) {
                    ibStart.startAnimation(anim);
                    botContainer.startAnimation(anim);
                }
                AlphaAnimation animation = new AlphaAnimation(0f, 1f);
                animation.setDuration(300);
                bottomProgress.startAnimation(animation);
                bottomProgress.setVisibility(VISIBLE);
            }
        }
    }

    @Override
    protected void onPlayStateChanged(int playState) {
        super.onPlayStateChanged(playState);
        switch (playState) {
            case VideoView.STATE_IDLE:
                //播放器release后进入此状态
                thumb.setVisibility(VISIBLE);
                bottomProgress.setProgress(0);
                bottomProgress.setSecondaryProgress(0);
                seekBar.setProgress(0);
                seekBar.setSecondaryProgress(0);
                bottomProgress.setVisibility(GONE);
                botContainer.setVisibility(GONE);
                ibStart.setVisibility(GONE);
                break;
            case VideoView.STATE_START_ABORT:
            case VideoView.STATE_PREPARING:
                //播放器replay后进入此状态
                bottomProgress.setVisibility(GONE);
                botContainer.setVisibility(GONE);
                ibStart.setVisibility(GONE);
                break;
            case VideoView.STATE_PREPARED:
//                thumb.setVisibility(GONE);
                break;
            case VideoView.STATE_PLAYING:
                thumb.setVisibility(GONE);
                ibStart.setImageResource(R.drawable.video_pause_click_selector);
                if (mControlWrapper.isShowing()) {
                    bottomProgress.setVisibility(GONE);
                    botContainer.setVisibility(VISIBLE);
                } else {
                    bottomProgress.setVisibility(VISIBLE);
                    botContainer.setVisibility(GONE);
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
                ibStart.setVisibility(GONE);
                thumb.setVisibility(VISIBLE);
                bottomProgress.setVisibility(GONE);
                botContainer.setVisibility(GONE);
                break;
            case VideoView.STATE_PLAYBACK_COMPLETED:
                bottomProgress.setProgress(0);
                bottomProgress.setSecondaryProgress(0);
                seekBar.setProgress(0);
                seekBar.setSecondaryProgress(0);
                bottomProgress.setVisibility(GONE);
                botContainer.setVisibility(GONE);
                thumb.setVisibility(VISIBLE);
                ibStart.setVisibility(GONE);
                break;
        }
    }

    @Override
    public void setProgress(int duration, int position) {
        if (!mIsDragging) {
            if (duration > 0) {
                seekBar.setEnabled(true);
                int pos = (int) (position * 1.0 / duration * seekBar.getMax());
                seekBar.setProgress(pos);
                bottomProgress.setProgress(pos);
            } else {
                seekBar.setEnabled(false);
            }
            int bufferPercentage = mControlWrapper.getBufferedPercentage();
            if (bufferPercentage >= 95) { //解决缓冲进度不能100%问题
                seekBar.setSecondaryProgress(seekBar.getMax());
                bottomProgress.setSecondaryProgress(bottomProgress.getMax());
            } else {
                seekBar.setSecondaryProgress(bufferPercentage * 10);
                bottomProgress.setSecondaryProgress(bufferPercentage * 10);
            }
            totalTime.setText(AppUtil.stringForTime(duration));
            currTime.setText(AppUtil.stringForTime(position));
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
            currTime.setText(AppUtil.stringForTime((int) newPosition));
        }
    }
}
