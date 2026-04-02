package com.sharker.http

import com.sharker.app.PersistentStorage
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * @description:有网络时的缓存
 * @author:  79120
 * @date :   2022/6/14 9:45
 */
class OnlineCacheInterceptor : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        val cacheValue = request.cacheControl.toString()

        if (PersistentStorage.userInfo!=null){
            RetrofitFactory.getInstance().apiService
                .userData
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe()
        }
        //  val service: ApiService = ServiceManager.getService(ApiService::class.java)
        if (cacheValue.isEmpty()) {
            return response
        }

        return response.newBuilder()
            .header("Cache-Control", cacheValue)
            .removeHeader("Pragma")
            .build()
    }
}