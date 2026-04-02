package com.sharker.video.view;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.sharker.R;
import com.sharker.util.AppUtil;

public class VodControlView extends FrameLayout {
    public ImageButton ibShare;
    private TextView tvTitle;
    private LinearLayout topContainer;
    private TextView currTime;
    private SeekBar seekBar;
    private TextView totalTime;
    private ImageButton ibFull;
    public ImageButton ibVoice;
    private LinearLayout botContainer;
    private ProgressBar bottomProgress;
    private OnControlViewClickListener onControlViewClickListener;

    public VodControlView(@NonNull Context context) {
        this(context, null);
    }

    public VodControlView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VodControlView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater inflater = (LayoutInflater) context
                .getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        inflater.inflate(R.layout.view_player_vod_control, this);
        tvTitle = findViewById(R.id.tv_title);
//        ImageButton ibScreen = findViewById(R.id.ib_screen);
         ibVoice = findViewById(R.id.ib_voice);
        ImageButton ibMore = findViewById(R.id.ib_more);
        ibShare = findViewById(R.id.ib_share);
        topContainer = findViewById(R.id.top_container);
        currTime = findViewById(R.id.curr_time);
        seekBar = findViewById(R.id.seekBar);
        totalTime = findViewById(R.id.total_time);
        ibFull = findViewById(R.id.ib_full);
        botContainer = findViewById(R.id.bot_container);
        bottomProgress = findViewById(R.id.bottom_progress);

//        ibScreen.setOnClickListener(v -> {
//            if (onControlViewClickListener != null) {
//                onControlViewClickListener.onScreenCost();
//            }
//        });
        ibVoice.setOnClickListener(v -> {
            if (onControlViewClickListener != null) {
                onControlViewClickListener.onAudio();
            }
        });
        ibShare.setOnClickListener(v -> {
            if (onControlViewClickListener != null) {
                onControlViewClickListener.onShare();
            }
        });
        ibMore.setOnClickListener(v -> {
            if (onControlViewClickListener != null) {
                onControlViewClickListener.onMore();
            }
        });
        ibFull.setOnClickListener(v -> {
            if (onControlViewClickListener != null) {
                onControlViewClickListener.onEnlarge();
            }
        });
    }

    public void updateProgress(long progress) {
        currTime.setText(AppUtil.stringForTime((int) progress));
    }

    /**
     * 更新SeekBar
     *
     * @param duration         总进度
     * @param position         当前进度
     * @param bufferPercentage 缓冲进度
     */
    public void updateSeekBar(int duration, int position, int bufferPercentage) {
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
        FrameLayout.LayoutParams progressParam = (LayoutParams) bottomProgress.getLayoutParams();
        progressParam.setMargins(space, 0, space, 0);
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
        ibShare.setVisibility(normal ? GONE : VISIBLE);
        tvTitle.setVisibility(normal ? INVISIBLE : VISIBLE);
    }

    public void setTitle(String title) {
        tvTitle.setText(title);
    }

    public void show(Animation animation) {
        topContainer.setVisibility(VISIBLE);
        botContainer.setVisibility(VISIBLE);
        bottomProgress.setVisibility(GONE);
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
        if (isAll) {
            bottomProgress.setVisibility(GONE);
        } else {
            AlphaAnimation anim = new AlphaAnimation(0f, 1f);
            anim.setDuration(300);
            bottomProgress.startAnimation(anim);
            bottomProgress.setVisibility(VISIBLE);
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

//        void onScreenCost();

        void onAudio();

        void onShare();

        void onMore();
    }

    /**
     * 设置提示view中的点击操作 监听
     *
     * @param l 监听事件
     */
    public void setOnControlViewClickListener(OnControlViewClickListener l) {
        onControlViewClickListener = l;
    }

    public void setOnSeekBarChangeListener(SeekBar.OnSeekBarChangeListener onSeekBarChangeListener) {
        seekBar.setOnSeekBarChangeListener(onSeekBarChangeListener);
    }
}
