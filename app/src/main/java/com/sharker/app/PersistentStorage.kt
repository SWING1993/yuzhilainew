package com.sharker.app

import android.content.Context
import com.common.*
import com.sharker.bean.UserData
import com.tencent.mmkv.MMKV

/**
 * @description:
 * @author:  79120
 * @date :   2022/6/9 13:55
 */
object PersistentStorage : MMKVOwner {
    var privacyShow by mmkvBool()

    var userToken by mmkvString(default = "")
    var userInfo by mmkvParcelable<UserData>()
    var showUpdateDesc by mmkvBool(default = true)

    var lastStore by mmkvInt()
    var danmuShow by mmkvBool(default = true)
    var note by mmkvString()
    var badgeVersion by mmkvString()

    @JvmStatic
    fun init(context: Context) {
        val rootDir = MMKV.initialize(context)
        println("mmkv root: $rootDir")
    }

    @JvmStatic
    fun clearUserInfo() {
        userToken = ""
        userInfo = null
    }

}