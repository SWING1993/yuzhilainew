package com.sharker.bean.user

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class WxUserInfo(
    var unionid: String?,
    var nickname: String?,
    var img_url: String?
) : Parcelable