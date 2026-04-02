package com.sharker.player;

import android.os.Parcelable;

import androidx.annotation.Nullable;

public interface IPlayback {
    /**
     * 播放
     *
     * @param course 音频
     */
    void play(Parcelable course);

    /**
     * 暂停
     */
    void pause();

    /**
     * 停止
     */
    void stop();

    /**
     * 音频是否正在播放
     */
    boolean isPlaying();

    /**
     * 播放倍速
     */
    void setSpeed(float speed);

    /**
     * 设置定时
     */
    void setTimer(long time);

    /**
     * 播放进度
     */
    int getProgress();

    /**
     * 播放状态
     */
    int getPlayState();

    /**
     * 获取播放倍速
     */
    float getSpeed();

    /**
     * 当前播放的音频源
     */
    Parcelable getCurrentCourse();

    /**
     * 快进
     */
    void seekTo(int progress);

    /**
     * 注册播放事件回调
     */
    void registerCallback(Callback callback);

    /**
     * 饭注册播放事件回调
     */
    void unregisterCallback(Callback callback);

    /**
     * 释放资源
     */
    void release();

    /**
     * 播放事件
     */
    interface Callback {

        /**
         * 监听到播放音频Course改变
         *
         * @param course 改变后播放的音频
         */
        void onSwitchMedia(@Nullable Parcelable course);

        /**
         * 监听到播放完毕
         */
        void onComplete();

        /**
         * 监听到播放出错
         *
         * @param error 错误
         */
        void onError(String error);

        /**
         * 监听到播放状态变化
         *
         * @param state 当前播放状态
         */
        void onPlayStatusChanged(int state);

        /**
         * 定时即时
         *
         * @param time 毫秒值
         */
        void onTime(long time);

        /**
         * 定时完毕
         */
        void onFinish();
    }
}
