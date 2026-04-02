package com.sharker.util;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ContextThemeWrapper;

import com.sharker.app.Constant;
import com.sharker.bean.LiveColumnData;
import com.sharker.ui.live.action.LiveBrowseActivity;
import com.sharker.ui.main.H5Activity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Formatter;
import java.util.Locale;

public class AppUtil {

    /**
     * 图片等网络资源域名拼接
     */
    public static String unitUrl(String url) {
        if (TextUtils.isEmpty(url)) {
            return null;
        }
        return Constant.DOMAIN_URL.concat(url);
    }

    /**
     * 手机格式
     */
    public static boolean isPhone(String phone) {
        if (TextUtils.isEmpty(phone)) {
            return false;
        } else {
            String regex = "^(1)\\d{10}$";
            return phone.matches(regex);
        }
    }

    public static boolean isEmail(String strEmail) {
        String strPattern = "^[a-zA-Z0-9][\\w.-]*[a-zA-Z0-9]@[a-zA-Z0-9][\\w.-]*[a-zA-Z0-9]\\.[a-zA-Z][a-zA-Z.]*[a-zA-Z]$";
        if (TextUtils.isEmpty(strPattern)) {
            return false;
        } else {
            return strEmail.matches(strPattern);
        }
    }


    /**
     * 格式化时间
     *
     * @param millis 毫秒值
     * @return x.x小时--x.x分钟--x.x秒
     */
    public static String formatDuration(long millis) {
//        if (millis >= 3600000) {
        return BigDecimal.valueOf(millis).divide(BigDecimal.valueOf(3600000), 1, RoundingMode.UP).toString();
//        return time.concat("小时");
//        } else if (millis >= 60000) {
//            String time = BigDecimal.valueOf(millis).divide(BigDecimal.valueOf(60000), 1, BigDecimal.ROUND_HALF_UP).toString();
//            return time.concat("分钟");
//        } else {
//            String time = BigDecimal.valueOf(millis).divide(BigDecimal.valueOf(1000), 1, BigDecimal.ROUND_HALF_UP).toString();
//            return time.concat("秒");
//        }
    }

    public static void copyUrl(Context context, String text) {
        ClipboardManager mClipboardManager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData mClipData = ClipData.newPlainText("Label", text);
        if (mClipboardManager != null) {
            mClipboardManager.setPrimaryClip(mClipData);
        }
        ToastUtils.show(context, "链接已复制到剪切板");
    }

    /*
     * 获取网络类型
     */
    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivity = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivity != null) {
            NetworkInfo info = connectivity.getActiveNetworkInfo();
            return info != null && info.isConnected();
        }
        return false;
    }

    public static boolean isWiFi(Context context) {
        ConnectivityManager connectivity = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivity != null) {
            NetworkInfo wifiNetworkInfo = connectivity.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            return wifiNetworkInfo != null && wifiNetworkInfo.isConnected();
        }
        return false;
    }

    /**
     * 下载速度文本
     */
    public static String getTextSpeed(long speed) {
        String text = "";
        if (speed >= 0 && speed < 1024) {
            text = speed + " B/s";
        } else if (speed >= 1024 && speed < (1024 * 1024)) {
            text = String.format(Locale.CHINA, "%3.2f KB/s", (float) speed / 1024);
        } else if (speed >= (1024 * 1024) && speed < (1024 * 1024 * 1024)) {
            text = String.format(Locale.CHINA, "%3.2f MB/s", (float) speed / (1024 * 1024));
        }
        return text;
    }

    /**
     * Get activity from context object
     *
     * @param context something
     * @return object of Activity or null if it is not Activity
     */
    public static Activity scanForActivity(Context context) {
        if (context == null) return null;
        if (context instanceof Activity) {
            return (Activity) context;
        } else if (context instanceof ContextThemeWrapper) {
            return scanForActivity(((ContextThemeWrapper) context).getBaseContext());
        }
        return null;
    }

    public static AppCompatActivity scanForAppCompatActivity(Context context) {
        if (context == null) return null;
        if (context instanceof AppCompatActivity) {
            return (AppCompatActivity) context;
        } else if (context instanceof ContextThemeWrapper) {
            return scanForAppCompatActivity(((ContextThemeWrapper) context).getBaseContext());
        }
        return null;
    }

    public static String stringForTime(int timeMs) {
        if (timeMs <= 0 || timeMs >= 24 * 60 * 60 * 1000) {
            return "00:00";
        }
        int totalSeconds = timeMs / 1000;
        int seconds = totalSeconds % 60;
        int minutes = (totalSeconds / 60) % 60;
        int hours = totalSeconds / 3600;
        StringBuilder stringBuilder = new StringBuilder();
        Formatter mFormatter = new Formatter(stringBuilder, Locale.getDefault());
        if (hours > 0) {
            return mFormatter.format("%d:%02d:%02d", hours, minutes, seconds).toString();
        } else {
            return mFormatter.format("%02d:%02d", minutes, seconds).toString();
        }
    }

    public static void toLive(Context context, LiveColumnData column) {
        if (column.getColumnId() < 0) {//单课
            if ((column.getColumnStatus() == 2 || column.getColumnStatus() == 4)
                    && (column.getColumnPrice() == 0 || column.purchased())) {//可会看 | 直播中 && 免费 | 已购
                LiveBrowseActivity.launch(context, column.getLiveList().get(0).getLiveId());
            } else {
                H5Activity.launch(context, column.getColumnDescUrl());
            }
        } else if (column.getColumnId() > 0) {//是专栏
            H5Activity.launch(context, column.getColumnDescUrl());
        }
    }
}
