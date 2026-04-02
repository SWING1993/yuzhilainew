package com.sharker.ui.user.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class FavoritesManager {
    private static final String PREFS_FILE = "favoritesPrefs";
    private static final String FAVORITE_PREFIX = "favorite_";

    // 添加徽标识
    public static void addFavorite(Context context, String tagId) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(FAVORITE_PREFIX + tagId, true);
        editor.apply();
    }

    // 检索所有徽标识
    public static Set<String> getFavorites(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
        Set<String> favorites = new HashSet<>();
        Map<String, ?> all = sharedPreferences.getAll();
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            if (entry.getKey().startsWith(FAVORITE_PREFIX) && entry.getValue() instanceof Boolean && (Boolean) entry.getValue()) {
                favorites.add(entry.getKey().substring(FAVORITE_PREFIX.length()));
            }
        }
        return favorites;
    }

    // 移除某个徽标识
    public static void removeFavorite(Context context, String tagId) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(FAVORITE_PREFIX + tagId);
        editor.apply();
    }

}
