package com.sharker.util;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

public class AppStoreUtils {

    /**
     * 跳转到应用商店评分
     */
    public static void goAppShop(Context context, String myAppPkg) {
        if (TextUtils.isEmpty(myAppPkg)) {
            return;
        }

        Uri uri = Uri.parse("market://details?id=" + myAppPkg);
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (Exception e) {
            // 如果没有该应用商店，则显示系统弹出的应用商店列表供用户选择
        }
    }
}
