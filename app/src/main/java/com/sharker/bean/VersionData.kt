package com.sharker.bean

import android.os.Parcelable
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

/**
 * @description:
 * @author:  79120
 * @date :   2021/11/19 9:41
 */
@Parcelize
data class VersionData(
    var fileDomain: String,
    var latestAndroidDownloadUrl: String,
    var updateStrategy: Int,
    var latestVersionDesc: String,
    var latestVersionId: String
) : Parcelable {
    //不弹窗
    @IgnoredOnParcel
    private val strategyNone = 0

    //推荐更新
    @IgnoredOnParcel
    private val strategySuggest = 1

    //强制更新
    @IgnoredOnParcel
    private val strategyForce = 2

    fun canUpdate(): Boolean {
        return updateStrategy != strategyNone
    }

    fun forceUpdate(): Boolean {
        return updateStrategy == strategyForce
    }

    fun apkUrlCreate(): String {
        return fileDomain.plus(latestAndroidDownloadUrl)
    }

}