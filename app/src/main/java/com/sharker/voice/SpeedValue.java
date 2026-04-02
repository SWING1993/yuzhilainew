package com.sharker.voice;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 倍速值
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({SpeedValue.Half, SpeedValue.Normal, SpeedValue.OneQuartern, SpeedValue.OneHalf,
        SpeedValue.Twice,})
public @interface SpeedValue {
    /**
     * 0.5倍速
     */
    int Half = 0x001;
    /**
     * 正常倍速
     */
    int Normal = 0x002;
    /**
     * 1.25倍速
     */
    int OneQuartern = 0x003;
    /**
     * 1.5倍速
     */
    int OneHalf = 0x004;
    /**
     * 2倍速
     */
    int Twice = 0x005;

    int value() default Normal;

}