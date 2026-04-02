package com.sharker.util;

import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ViewUtil {

    public static void show(View view, ViewGroup group) {
        if (group == null || view == null) {
            return;
        }
        group.removeView(view);
        group.addView(view);
        group.bringChildToFront(view);
//        view.bringToFront();
    }

    public static void hide(ViewGroup group, View view) {
        if (view != null && group != null) {
            group.removeView(view);
        }
    }

    //判断重复点击 true
    // 两次点击间隔不能少于1000ms
    private static final int FAST_CLICK_DELAY_TIME = 1000;
    private static long lastClickTime;

    public static boolean isFastClick() {
        boolean flag = true;
        long currentClickTime = System.currentTimeMillis();
        if ((currentClickTime - lastClickTime) >= FAST_CLICK_DELAY_TIME) {
            flag = false;
        }
        lastClickTime = currentClickTime;
        return flag;
    }

    /**
     * 名字加星
     *
     * @param showName
     * @return
     */
    public static String privacyStr(String showName) {
        StringBuilder sb = new StringBuilder();
        if (!TextUtils.isEmpty(showName) && showName.length() > 0) {
            for (int i = 0; i < showName.length(); i++) {
                char c = showName.charAt(i);
                if (i >= 1) {
                    if (i == showName.length()-1) {
                        sb.append(c);
                    } else {
                        sb.append('*');
                    }
                } else {
                    sb.append(c);
                }
            }

        }
        return sb.toString();//方法2：输出“舒**”
    }
}
