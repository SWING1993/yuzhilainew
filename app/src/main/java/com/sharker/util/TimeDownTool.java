package com.sharker.util;

import android.os.CountDownTimer;

/**
 * 倒计时工具
 */
public class TimeDownTool extends CountDownTimer {
    private OnTimeDownListener onTimeDownListener;

    public void setOnTimeDownListener(OnTimeDownListener onTimeDownListener) {
        this.onTimeDownListener = onTimeDownListener;
    }

    public TimeDownTool(long millisInFuture, long countDownInterval) {
        super(millisInFuture, countDownInterval);
    }

    @Override
    public void onFinish() {
        if (onTimeDownListener != null) {
            onTimeDownListener.onFinish();
        }
    }

    @Override
    public void onTick(long millisUntilFinished) {
        if (onTimeDownListener != null) {
            onTimeDownListener.onTick(millisUntilFinished);
        }
    }


    public interface OnTimeDownListener {

        void onFinish();

        void onTick(long millisUntilFinished);
    }
}
