package com.sharker.http

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.google.gson.Gson
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage
import com.sharker.app.PersistentStorage.userToken
import com.sharker.bean.ApiResult
import com.sharker.bean.UNAUTHORIZED
import com.sharker.ui.main.MainActivity
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Response
import okhttp3.ResponseBody
import okio.Buffer
import okio.Utf8
import java.io.IOException
import java.lang.ref.WeakReference
import java.nio.charset.Charset


class TokenInterceptor(ctx: Context) : Interceptor {
    private val ctxRef = WeakReference(ctx)

    private val UTF8 = Charset.forName("UTF-8")
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        try {
            val responseBody: ResponseBody? = response.body
            val source = responseBody?.source()
            source?.request(Long.MAX_VALUE) // Buffer the entire body.
            val buffer: Buffer? = source?.buffer()
            var charset: Charset = UTF8
            val contentType: MediaType? = responseBody?.contentType()
            if (contentType != null) {
                charset = contentType.charset(UTF8)!!
            }
            val bodyString: String? = buffer?.clone()?.readString(charset)
            var data = Gson().fromJson(bodyString, ApiResult::class.java)
            if (data.code == UNAUTHORIZED) {
             //   response.body?.close();
                if (PersistentStorage.userInfo==null){
                    return response
                }
                PersistentStorage.clearUserInfo()
                Handler(Looper.getMainLooper()).post {
                    ctxRef.get()?.let {
                        val intent = Intent(it, MainActivity::class.java)
                        intent.putExtra(Constant.KEY_LOG, Constant.LOGOUT)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK

                        it.startActivity(intent)
                    }
                }

            }
        } catch (e: Exception) {

        }
        return response;
    }
}