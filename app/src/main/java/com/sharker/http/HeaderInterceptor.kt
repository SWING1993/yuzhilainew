package com.sharker.http

import com.sharker.BuildConfig
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

class HeaderInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request: Request = chain.request()
        val baseUrl = request.header("base_url")
        if (baseUrl.isNullOrEmpty()) {
            return chain.proceed(
                request.newBuilder()
                    .addHeader("App-Token", PersistentStorage.userToken)
                    .addHeader("App-Version", BuildConfig.VERSION_NAME)
                    .addHeader("App-Platform", Constant.PLATFORM)
                    .build()
            )
        } else {
            val newBaseUrl = baseUrl.toHttpUrl()
            return chain.proceed(
                request.newBuilder()
                    .removeHeader("base_url")
                    .url(newBaseUrl)
                    .build()
            )
        }
    }
}