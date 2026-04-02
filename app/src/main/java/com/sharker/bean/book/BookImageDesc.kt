package com.sharker.bean.book

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
class BookImageDesc(
    var imageWidth: Int,
    var imageUrl: String?,
    var imageHeight: Int
) : Parcelable