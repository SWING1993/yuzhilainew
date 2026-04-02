package com.sharker.bean

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/15 11:09
 */
@Parcelize
class LiveTopicChapter (
    //章节ID
    var chapterId: Int = 0,

    //专栏ID
    var columnId: Int = 0,

    //章节名称
    var chapterName: String = "",

    //单课列表
    var liveList: List<LiveItem> = emptyList()
):Parcelable