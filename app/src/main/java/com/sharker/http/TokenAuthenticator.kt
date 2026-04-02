package com.sharker.http

import android.content.Context
import android.content.Intent
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage
import com.sharker.ui.main.MainActivity
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.lang.ref.WeakReference


/**
 * @description:
 * @author:  79120
 * @date :   2022/8/29 13:40
 */
class TokenAuthenticator(ctx: Context) : Authenticator {
    private val ctxRef = WeakReference(ctx)

    /**
     * Token过期后调登录接口自动刷新
     * 若自动刷新失败，在Error同意处理并跳转到登录界面
     **/
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.code == 401) {
//            val account: String = Utils.getAccount()
//            val encryptPassword: String = Utils.getEncryptPassword()
//            if (Utils.isNonEmpty(account) && Utils.isNonEmpty(encryptPassword)) {
//                val httpApi: HttpApi = RetrofitFactory.createRetrofit(false)
//                    .create(HttpApi::class.java) //注意：刷新Token不能再拦截，否则就会陷入无限循环
//                //同步刷新Token
//                val responseCall: Call<SeengeneResponse<LoginResponseBody>> =
//                    httpApi.requestToken(LoginRequestBody(account, encryptPassword))
//                val execute: retrofit2.Response<SeengeneResponse<LoginResponseBody>> =
//                    responseCall.execute()
//                if (!execute.isSuccessful()) {
//                    return null
//                }
//                val body: SeengeneResponse<LoginResponseBody>? = execute.body()
//                if (body != null) {
//                    val data: LoginResponseBody = body.getData()
//                    if (data != null) {
//                        val token: String = data.getToken()
//                        //保存Token
//                        Utils.saveLoginToken(token)
//                        return response.request().newBuilder()
//                            .header(Config.HTTP_TOKEN_KET, token)
//                            .build()
//                    }
//                }
//            }
            PersistentStorage.clearUserInfo()
            ctxRef.get()?.let {
                val intent = Intent(it, MainActivity::class.java)
                intent.putExtra(Constant.KEY_LOG, Constant.LOGOUT)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                it.startActivity(intent)
            }
        }
        return response.request
    }
}