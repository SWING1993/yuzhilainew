package com.sharker.http

import android.content.Context
import com.sharker.app.Constant
import com.sharker.util.NetUtil
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

/**
 * 云端响应头拦截器，用来配置缓存策略
 * Dangerous interceptor that rewrites the server's cache-control header.
 */
class OfflineCacheInterceptor(private val context: Context) : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        var request: Request = chain.request()
        val cacheValue = request.cacheControl.toString()
        if (cacheValue.isEmpty()&&NetUtil.isNetworkAvailable(context)) {
            return chain.proceed(request)
        }
        if (!NetUtil.isNetworkAvailable(context)) {
            request = request.newBuilder()
                .header("Cache-Control", Constant.CACHE_CONTROL_CACHE)
                .removeHeader("Pragma")
                .build()
        }
        return chain.proceed(request)
    }
}