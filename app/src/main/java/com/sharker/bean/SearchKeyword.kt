package com.sharker.bean

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 搜索关键词
 */
@Parcelize
class SearchKeyword(
    var type: String,
    var keywords: List<String>
) : Parcelable