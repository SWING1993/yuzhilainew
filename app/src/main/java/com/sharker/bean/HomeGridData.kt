package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil
import com.sharker.app.Constant

class HomeGridData(
    val id: String?,
    val title: String?,
    val subtitle: String?,
    val cover: String?
) {

    constructor(data: ShortCourseData) : this(
        data.shortVideoId.toString(),
        data.shortVideoTitle,
        data.albumTitle,
        Constant.DOMAIN_URL.plus(data.shortVideoMediaCover)
    )

    constructor(data: ConsultCaseData) : this(
        data.caseId,
        data.caseTitle,
        data.caseSubtitle,
        Constant.DOMAIN_URL.plus(data.caseCover)
    )

    constructor(data: String) : this(
        data,
        data,
        data,
        Constant.DOMAIN_URL.plus(data)
    )

    companion object {
        val differ = object : DiffUtil.ItemCallback<HomeGridData>() {
            override fun areItemsTheSame(oldItem: HomeGridData, newItem: HomeGridData): Boolean {
                return oldItem.title == newItem.title
            }

            override fun areContentsTheSame(oldItem: HomeGridData, newItem: HomeGridData): Boolean {
                return oldItem.subtitle == newItem.subtitle
            }
        }
    }
}