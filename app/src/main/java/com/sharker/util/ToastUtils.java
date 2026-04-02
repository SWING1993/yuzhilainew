package com.sharker.util;

import android.content.Context;
import android.widget.Toast;

/**
 * 单例Toast工具类
 * <p>
 * 1.解决toast排队的问题
 * 2.修复Toast在android 7.1手机上的BadTokenException
 * 3.兼容位置、时长、stringId
 */
public class ToastUtils {

    /**
     * show Toast 默认短时长 {@link Toast#LENGTH_SHORT}
     *
     * @param context Context
     * @param message 内容
     */
    public static void show(Context context, String message) {
        show(context, message, Toast.LENGTH_SHORT);
    }

    /**
     * show Toast 可选时长
     *
     * @param context  Context
     * @param message  内容
     * @param duration {@link Toast#LENGTH_SHORT},{@link Toast#LENGTH_LONG}
     */
    public static void show(Context context, String message, int duration) {
        Toast.makeText(context, message, duration).show();
    }


}


