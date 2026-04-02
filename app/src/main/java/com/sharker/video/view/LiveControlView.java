package com.sharker.video.view;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.sharker.R;
import com.sharker.util.AppUtil;
import com.sharker.util.CheckClickUtils;

public class LiveControlView extends FrameLayout implements View.OnClickListener {
    private TextView tvTitle;
    private TextView tvNum;
    private View topContainer;
    private View botContainer;
    private ImageButton ibFull;
    private ProgressBar bottomProgress;
    private TextView currTime;
    private TextView totalTime;
    private SeekBar seekBar;
    private View llInput;
    private ImageButton ibDanmu;
    private ImageView ivCard;
    private OnControlViewClickListener mOnControlViewClickListener;

    public LiveControlView(@NonNull Context context) {
        this(context, null);
    }

    public LiveControlView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LiveControlView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        inflate(context, R.layout.view_player_live_control, this);
        tvTitle = findViewById(R.id.tv_title);
        tvNum = findViewById(R.id.tv_num);
        ImageButton ibShare = findViewById(R.id.ib_share);
        ImageButton ibVoice = findViewById(R.id.ib_voice);
        topContainer = findViewById(R.id.top_container);
        ibShare.setOnClickListener(this);
        ibVoice.setOnClickListener(this);
    }

    public void setBottomInfoBar(boolean isLive) {
        if (isLive) {
            inflate(getContext(), R.layout.layout_live_bottombar, this);
            llInput = findViewById(R.id.ll_input);
            ibDanmu = findViewById(R.id.ib_danmu);
            TextView tvInput = findViewById(R.id.input);
            ibDanmu.setOnClickListener(this);
            tvInput.setOnClickListener(this);
            tvNum.setVisibility(VISIBLE);
        } else {
            inflate(getContext(), R.layout.layout_vod_bottombar, this);
            bottomProgress = findViewById(R.id.bottom_progress);
            currTime = findViewById(R.id.curr_time);
            seekBar = findViewById(R.id.seekBar);
            totalTime = findViewById(R.id.total_time);
            tvNum.setVisibility(GONE);
        }
        botContainer = findViewById(R.id.bot_container);
        ibFull = findViewById(R.id.ib_full);
        ibFull.setOnClickListener(this);
    }

    public void updateProgress(long progress) {
        if (currTime != null) {
            currTime.setText(AppUtil.stringForTime((int) progress));
        }
    }

    /**
     * 更新SeekBar
     *
     * @param duration         总进度
     * @param position         当前进度
     * @param bufferPercentage 缓冲进度
     */
    public void updateSeekBar(int duration, int position, int bufferPercentage) {
        if (seekBar == null
                || bottomProgress == null
                || totalTime == null
                || currTime == null) {
            return;
        }
        if (duration > 0) {
            seekBar.setEnabled(true);
            int pos = (int) (position * 1.0 / duration * seekBar.getMax());
            seekBar.setProgress(pos);
            bottomProgress.setProgress(pos);
        } else {
            seekBar.setEnabled(false);
        }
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

    /**
     * 适配刘海屏
     */
    public void adapterCutout(int orientation, int cutout) {
        int space = 0;
        if (orientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                || orientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE) {
            space = cutout;
        }
        if (bottomProgress != null) {
            LayoutParams params = ((LayoutParams) bottomProgress.getLayoutParams());
            params.setMargins(space, 0, space, 0);
        }
        topContainer.setPadding(space, 0, space, 0);
        botContainer.setPadding(space, 0, space, 0);
    }

    /**
     * 横竖屏切换控件显示
     *
     * @param normal 竖屏状态下
     */
    public void toggleWidgetByFull(boolean normal) {
        ibFull.setVisibility(normal ? VISIBLE : GONE);
        tvTitle.setVisibility(normal ? INVISIBLE : VISIBLE);
        if (llInput != null) {
            llInput.setVisibility(normal ? INVISIBLE : VISIBLE);
        }
        if (ivCard != null) {
            ivCard.setVisibility(normal ? GONE : VISIBLE);
        }
    }

    public void setTitle(String title) {
        tvTitle.setText(title);
    }

    public void setNum(int num) {
        tvNum.setText(String.format(getContext().getString(R.string.live_online_count), num));
    }

    public void setShowDanmuku(boolean isShow) {
        if (ibDanmu != null) {
            ibDanmu.setSelected(isShow);
        }
    }

    public void show(Animation animation) {
        topContainer.setVisibility(VISIBLE);
        botContainer.setVisibility(VISIBLE);
        if (bottomProgress != null) {
            bottomProgress.setVisibility(GONE);
        }
        if (animation != null) {
            topContainer.startAnimation(animation);
            botContainer.startAnimation(animation);
        }
    }

    public void hide(Animation animation, boolean isAll) {
        topContainer.setVisibility(GONE);
        botContainer.setVisibility(GONE);
        if (animation != null) {
            topContainer.startAnimation(animation);
            botContainer.startAnimation(animation);
        }
        if (bottomProgress != null) {
            if (isAll) {
                bottomProgress.setVisibility(GONE);
            } else {
                AlphaAnimation anim = new AlphaAnimation(0f, 1f);
                anim.setDuration(300);
                bottomProgress.startAnimation(anim);
                bottomProgress.setVisibility(VISIBLE);
            }
        }
    }

    @Override
    public void onClick(View v) {
        if (mOnControlViewClickListener == null || CheckClickUtils.isInvalidClick(v)) {
            return;
        }
        switch (v.getId()) {
            case R.id.ib_share:
                mOnControlViewClickListener.onShare();
                break;
            case R.id.ib_voice:
                mOnControlViewClickListener.onAudio();
                break;
            case R.id.ib_full:
                mOnControlViewClickListener.onEnlarge();
                break;
            case R.id.ib_danmu:
                mOnControlViewClickListener.onToggleShowDanmu();
                break;
            case R.id.input:
                mOnControlViewClickListener.onShowInputView();
                break;
        }
    }

    /**
     * 提示view中的点击操作
     */
    public interface OnControlViewClickListener {
        /**
         * 全屏
         */
        void onEnlarge();

        void onShare();

        void  onAudio();
//        void onTogglePlay();

        void onShowInputView();

        void onToggleShowDanmu();
    }

    /**
     * 设置提示view中的点击操作 监听
     *
     * @param l 监听事件
     */
    public void setOnControlViewClickListener(OnControlViewClickListener l) {
        mOnControlViewClickListener = l;
    }

    public void setOnSeekBarChangeListener(SeekBar.OnSeekBarChangeListener onSeekBarChangeListener) {
        if (seekBar != null) {
            seekBar.setOnSeekBarChangeListener(onSeekBarChangeListener);
        }
    }
}
