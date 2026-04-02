package com.sharker.voice;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 倍速值
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({TimerValue.CLOSE, TimerValue.COMPLETE, TimerValue.THIRTY, TimerValue.SIXTY})
public @interface TimerValue {
    /**
     * 不开启
     */
    int CLOSE = 0x001;
    /**
     * 播完本节
     */
    int COMPLETE = 0x002;
    /**
     * 30分钟
     */
    int THIRTY = 0x003;
    /**
     * 60分钟
     */
    int SIXTY = 0x004;

    int value() default CLOSE;
}