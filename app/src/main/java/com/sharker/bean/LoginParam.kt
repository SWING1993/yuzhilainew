package com.sharker.bean

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class LoginParam(
    var userTel: String? = null,
    var captcha: String? = null,
    var userWx: String? = null,
    var userNickname: String? = null,
    var userAvatar: String? = null
) : Parcelable