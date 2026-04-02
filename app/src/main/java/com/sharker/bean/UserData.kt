package com.sharker.bean

import android.os.Parcelable
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

@Parcelize
class UserData(
    var isNewUser: Boolean,
    var token: String?,
    var userAvatar: String,
    var userBalance: Int,
    var userId: String,
    var userNickname: String,
    var userPoints: Int,
    var userTel: String,
    //    - 1：正常用户 - 2：注销冷静期
    val userStatus: Int?,
    val learnSeconds: Int = 0,
    val albumHoldNum: Int = 0,
    @Deprecated("abandoned by back-end", ReplaceWith("agentUser"))
    var userType: Int,
    val agentUser: Boolean,
    var userWx: String?,
    var vipInfo: VipInfo?,
    val userCreateTime: String?,
) : Parcelable {
    @IgnoredOnParcel
    var appVersion: String? = null

    fun isUnRegistered(): Boolean {
        return userStatus == 2
    }
}

@Parcelize
class VipInfo(
    var sVip: Boolean = false,
    var skillVip: Boolean = false,
    var dataVip: Boolean = false,
    var managementVip: Boolean = false,
    var marketingVip: Boolean = false,
    var middleVip: Boolean = false,
    var skillVipEndTime: String? = null,
    var sVipEndTime: String? = null,
    var dataVipTime: String? = null,
    var managementVipEndTime: String? = null,
    var marketingVipEndTime: String? = null
) : Parcelable