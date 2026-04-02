//package com.sharker.util
//
//import android.Manifest
//import android.content.Intent
//import android.content.pm.PackageManager
//import android.net.Uri
//import android.provider.Settings
//import androidx.activity.result.ActivityResultLauncher
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.core.app.ActivityCompat
//import androidx.core.content.ContextCompat
//import androidx.fragment.app.FragmentActivity
//
//class PermissionManager(private val activity: FragmentActivity) {
//
//    private val permissionLauncher: ActivityResultLauncher<String> =
//        activity.registerForActivityResult(
//            ActivityResultContracts.RequestPermission()
//        ) { isGranted ->
//            if (isGranted) {
//                onPermissionGranted()
//            } else {
//                onPermissionDenied()
//            }
//        }
//    // 检查权限是否被授权
//    fun isPermissionGranted( permission: String): Boolean {
//        return ContextCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_GRANTED
//    }
//
//    fun checkAndRequestPermission(permission: String, onGranted: () -> Unit, onDenied: () -> Unit) {
//        if (ContextCompat.checkSelfPermission(
//                activity, permission
//            ) != PackageManager.PERMISSION_GRANTED
//        ) {
//            // 权限未被授予，请求权限
//            permissionLauncher.launch(permission)
//            // 设置回调
//            this.onGranted = onGranted
//            this.onDenied = onDenied
//        } else {
//            // 权限已授予，直接执行操作
//            onGranted()
//        }
//    }
//
//    private var onGranted: (() -> Unit)? = null
//    private var onDenied: (() -> Unit)? = null
//
//    private fun onPermissionGranted() {
//        onGranted?.invoke()
//        onGranted = null
//        onDenied = null
//    }
//
//    private fun onPermissionDenied() {
//        if (ActivityCompat.shouldShowRequestPermissionRationale(
//                activity, Manifest.permission.CAMERA)) {
//        // 用户之前拒绝了权限但未选择不再询问，可以解释为什么需要这个权限
//        } else {
//            // 用户选择了不再询问，可以引导用户去设置页面手动开启权限
//            onDenied?.invoke()
//            onDenied = null
//            onGranted = null
//        }
//    }
//
//     fun navigateToSettings() {
//        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
//        val uri = Uri.fromParts("package", activity.packageName, null)
//        intent.data = uri
//        activity.startActivity(intent)
//    }
//}