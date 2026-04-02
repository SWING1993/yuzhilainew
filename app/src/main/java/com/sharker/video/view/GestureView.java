package com.sharker.video.view;


import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.sharker.R;

import java.util.Locale;

import xyz.doikki.videoplayer.controller.ControlWrapper;
import xyz.doikki.videoplayer.controller.IGestureComponent;
import xyz.doikki.videoplayer.player.VideoView;
import xyz.doikki.videoplayer.util.PlayerUtils;


/**
 * 手势控制
 */
public class GestureView extends FrameLayout implements IGestureComponent {

    private ControlWrapper mControlWrapper;
    private LinearLayout mCenterContainer;
    private ImageView mIcon;
    private TextView mTextPercent;

    public GestureView(@NonNull Context context) {
        this(context, null);
    }

    public GestureView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public GestureView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    private void initView(Context context) {
        setVisibility(GONE);
        LayoutInflater.from(context).inflate(R.layout.layout_gesture, this);
        mCenterContainer = findViewById(R.id.center_container);
        mIcon = findViewById(R.id.iv_icon);
        mTextPercent = findViewById(R.id.tv_percent);
    }

    @Override
    public void attach(@NonNull ControlWrapper controlWrapper) {
        mControlWrapper = controlWrapper;
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public void onVisibilityChanged(boolean isVisible, Animation anim) {

    }

    @Override
    public void onPlayerStateChanged(int playerState) {

    }

    @Override
    public void onStartSlide() {
        mControlWrapper.hide();
        mCenterContainer.setVisibility(VISIBLE);
        mCenterContainer.setAlpha(1f);
    }

    @Override
    public void onStopSlide() {
        mCenterContainer.animate()
                .alpha(0f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        mCenterContainer.setVisibility(GONE);
                    }
                }).start();
    }

    @Override
    public void onPositionChange(int slidePosition, int currentPosition, int duration) {
        if (slidePosition > currentPosition) {
            mIcon.setImageResource(R.drawable.player_ic_action_fast_forward);
        } else {
            mIcon.setImageResource(R.drawable.player_ic_action_fast_rewind);
        }
        mTextPercent.setText(String.format("%s/%s", PlayerUtils.stringForTime(slidePosition), PlayerUtils.stringForTime(duration)));
    }

    @Override
    public void onBrightnessChange(int percent) {
        mIcon.setImageResource(R.drawable.player_ic_action_brightness);
        mTextPercent.setText(String.format(Locale.getDefault(), "%d%%", percent));
    }

    @Override
    public void onVolumeChange(int percent) {
        if (percent <= 0) {
            mIcon.setImageResource(R.drawable.player_ic_action_volume_off);
        } else {
            mIcon.setImageResource(R.drawable.player_ic_action_volume_up);
        }
        mTextPercent.setText(String.format(Locale.getDefault(), "%d%%", percent));
    }

    @Override
    public void onPlayStateChanged(int playState) {
        if (playState == VideoView.STATE_IDLE
                || playState == VideoView.STATE_START_ABORT
                || playState == VideoView.STATE_PREPARING
                || playState == VideoView.STATE_PREPARED
                || playState == VideoView.STATE_ERROR
                || playState == VideoView.STATE_PLAYBACK_COMPLETED) {
            setVisibility(GONE);
        } else {
            setVisibility(VISIBLE);
        }
    }

    @Override
    public void setProgress(int duration, int position) {

    }

    @Override
    public void onLockStateChanged(boolean isLock) {

    }

}
