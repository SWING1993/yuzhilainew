package com.sharker.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build

/**
 * NetWork Utils
 *
 * **Attentions**
 *  * You should add **android.permission.ACCESS_NETWORK_STATE** in manifest, to get network status.
 *
 */
@Suppress("DEPRECATION")
object NetUtil {
    /**
     * 网络是否可用
     * 不准确，即使连接但不能上网也会返回true
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val capability = cm?.getNetworkCapabilities(cm.activeNetwork)
            capability?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        } else {
            cm?.activeNetworkInfo?.isConnected == true
        }
    }

    /**
     * 判断MOBILE网络是否可用
     */
    fun isMobileConnected(context: Context?): Boolean {
        if (context != null) {
            val mConnectivityManager = context
                .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val mMobileNetworkInfo = mConnectivityManager
                .getNetworkInfo(ConnectivityManager.TYPE_MOBILE)
            if (mMobileNetworkInfo != null && mMobileNetworkInfo.isAvailable) {
                return mMobileNetworkInfo.isConnected
            }
        }
        return false
    }

    /**
     * 判断WIFI网络是否可用
     */
    fun isWifiConnected(context: Context?): Boolean {
        if (context != null) {
            val mConnectivityManager = context
                .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val mWiFiNetworkInfo = mConnectivityManager
                .getNetworkInfo(ConnectivityManager.TYPE_WIFI)
            if (mWiFiNetworkInfo != null && mWiFiNetworkInfo.isAvailable) {
                return mWiFiNetworkInfo.isConnected
            }
        }
        return false
    }
}