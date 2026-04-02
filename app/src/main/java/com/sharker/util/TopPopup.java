package com.sharker.util;

import static com.alibaba.sdk.android.feedback.impl.FeedbackAPI.activity;
import static com.sharker.util.StatusBarKt.getStatusBarHeight;

import android.Manifest;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;


import com.sharker.R;

public class TopPopup {

    private PopupWindow popupWindow;

    public void showPopup(View view, @NonNull Context context, String msg, String tip) {
        // 使用LayoutInflater来加载popup布局
        View popupView = LayoutInflater.from(context).inflate(R.layout.snack_bar_layout, null);
        TextView textView = popupView.findViewById(R.id.snacl_bar_title);

        //设置文本
        textView.setText(msg);
        TextView textViewSub = popupView.findViewById(R.id.snacl_bar_tip);
        textViewSub.setText(tip);
        // 创建PopupWindow实例，并设置布局宽高
        popupWindow = new PopupWindow(popupView, LinearLayout.LayoutParams.MATCH_PARENT,  LinearLayout.LayoutParams.WRAP_CONTENT);

        // 设置PopupWindow可以获取焦点，否则无法响应点击事件
        popupWindow.setFocusable(true);
        popupWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        // 显示PopupWindow，参数1为要附加的视图，参数2为y方向的偏移量，参数3为PopupWindow显示的位置
        popupWindow.showAtLocation(view, Gravity.TOP, 0, getStatusBarHeight(activity));
    }
    public static String getTextHead(String permission) {
        switch (permission) {
            case Manifest.permission.CAMERA :
                return "相机权限使用说明: ";
            case Manifest.permission.READ_EXTERNAL_STORAGE:
                return "存储权限使用说明: ";
            default:
                return null;
        }
    }
    public static String getTextContent(String permission) {
        switch (permission) {
            case Manifest.permission.CAMERA :
                return "实现您扫码、拍照、录视频等功能。";
            case Manifest.permission.READ_EXTERNAL_STORAGE:
                return "为了帮您实现分享照片、访问照片、保存照片等功能";
            default:
                return null;
        }
    }
    public static String getTextTips(String permission) {
        switch (permission) {
            case Manifest.permission.CAMERA :
                return "您未开启相机服务，请在系统设置中开启 ";
            case Manifest.permission.READ_EXTERNAL_STORAGE:
                return "需要您授权相册权限,请在系统设置中开启";
            default:
                return null;
        }
    }
    public void dismissPopup() {
        if (popupWindow != null && popupWindow.isShowing()) {
            popupWindow.dismiss();
            popupWindow = null;
        }
    }
}
