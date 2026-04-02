package com.sharker.util

import android.app.AlertDialog
import android.content.Context
import com.alibaba.sdk.android.feedback.impl.InterruptCallback


object PermissionUtils {


    fun showDialog(
        context: Context?, permission: String, message: String, callback: InterruptCallback
    ) {
        val normalDialog = AlertDialog.Builder(context)
        normalDialog.setTitle("即将进行敏感权限授权")
        normalDialog.setMessage(permission + "权限作用：" + message)
        normalDialog.setPositiveButton(
            "确定"
        ) { dialog, which -> callback.goOnRequest() }
        normalDialog.setNegativeButton(
            "取消"
        ) { dialog, which -> callback.stopRequest() }
        // 显示
        normalDialog.show()

    }


}