package com.sharker.ui.user.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class ReadStateManager {
    private static final String PREF_NAME = "ReadStates";
    private static final String KEY_PREFIX = "read_time_";

    private SharedPreferences sharedPreferences;

    public ReadStateManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setReadTime(String itemId, long readTime) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(KEY_PREFIX + itemId, readTime);
        editor.apply();
    }

    public long getReadTime(String itemId) {
        return sharedPreferences.getLong(KEY_PREFIX + itemId, -1L); // -1L 表示未读或未设置
    }

    // 移除某个徽标识
    public  void removeFavorite(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}