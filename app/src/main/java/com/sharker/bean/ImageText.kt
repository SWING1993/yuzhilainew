package com.sharker.bean

import android.os.Parcelable
import androidx.annotation.StringDef
import kotlinx.parcelize.Parcelize

/**
 * @description:
 * @author:  79120
 * @date :   2020/9/2 16:19
 */
@Parcelize
class ImageText(
    var body: String,
    /**title->标题，text->文本，img->图片*/
    @SourceType
    var type: String = Type_Text,
    var imgWidth: Int?=0,
    var imgHeight: Int?=0
) : Parcelable

const val Type_Text = "text"
const val Type_Img = "img"
const val Type_Title = "title"

@StringDef(Type_Text, Type_Img, Type_Title)
@Retention(AnnotationRetention.SOURCE)
annotation class SourceType