package com.sharker.util

import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.KeyEvent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.sharker.util.TopPopup.getTextTips

class PermissionManager(private val context: FragmentActivity) {
    var dialog: AlertDialog? = null

    // 权限请求的回调接口
    interface PermissionCallback {
        fun onPermissionGranted(permission: String)
        fun onPermissionDenied(permission: String)
        fun onPermissionDeniedPermanently(permission: String)
    }

    // 用于处理权限请求结果的ActivityResultLauncher
    private val requestPermissionLauncher: ActivityResultLauncher<String> =
        context.registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {

                // 权限被授予
                callback?.onPermissionGranted(requestedPermission)
            } else {
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        context, requestedPermission
                    )
                ) {
                    println("ccccccccc555")

                    // 用户之前拒绝了权限，但未选择不再询问
                    // 可以在这里显示解释为什么需要这个权限
                    callback?.onPermissionDenied(requestedPermission)
                } else {
                    println("ccccccccc666")
                    // 用户选择了不再询问或者这是第一次请求
                    // 可以在这里引导用户去设置页面手动开启权限

                    callback?.onPermissionDeniedPermanently(requestedPermission)
                }
            }
        }

    // 权限请求的回调
    private var callback: PermissionCallback? = null

    // 设置权限请求的回调
    fun setPermissionCallback(callback: PermissionCallback) {
        this.callback = callback
    }

    // 移除权限请求的回调
    fun removePermissionCallback() {
        this.callback = null
    }

    // 请求权限
    fun requestPermission(permission: String) {
        if (ContextCompat.checkSelfPermission(
                context, permission
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestedPermission = permission
            requestPermissionLauncher.launch(permission)
        } else {
            // 权限已授予，直接调用回调
            callback?.onPermissionGranted(permission)
        }
    }

    // 请求的权限，用于在回调中识别
    private var requestedPermission: String = ""

    // 导航到应用设置页面
    fun navigateToAppSettings(marketResult: ActivityResultLauncher<Intent>?,permission:String,type:String) {

        // 处理权限被拒绝的情况，例如显示一个Toast消息
        val builder = AlertDialog.Builder(context)
        builder.setCancelable(false); // 允许通过返回键关闭弹窗
        builder. setOnKeyListener { dialog, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_DOWN) {
                // 这里可以执行一些额外的逻辑，比如提示用户
                context.finish()
                return@setOnKeyListener true // 返回true表示事件已经被处理
            }
            false // 返回false表示事件没有被处理，会传递给下一个监听器
        }
        builder.setMessage(getTextTips(permission))
            .setPositiveButton("去设置", DialogInterface.OnClickListener { dialog, id ->
                // 用户点击了确定按钮后的操作
                val intent = Intent().apply {
                    action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                    data = Uri.parse("package:${context.packageName}")
                }
                marketResult?.launch(intent)
                dialog.dismiss()

            }).setNegativeButton("暂不", DialogInterface.OnClickListener { dialog, id ->
                //如何type等于1不关闭activity
                // 用户点击了取消按钮后的操作
                if (type == "0"){
                    context.finish()
                }
                dialog.dismiss()

            })
        dialog = builder.create()
        dialog?.show()


    }
}