package com.sharker.bean.live

import android.os.Parcelable
import androidx.recyclerview.widget.DiffUtil
import kotlinx.parcelize.Parcelize

/**
 * @description:
 * @author: 79120
 * @date :   2021/8/30 13:50
 */
@Parcelize
class Ppt(
    var createTime: String?,
    var liveId: Int? = null,
    var pptId: Int,
    var pptSort: Int? = null,
    var pptStatus: Int,//0下架，1枷锁，2解锁
    var pptUrl: String?
) : Parcelable {

    companion object {

        val diffCallback = object : DiffUtil.ItemCallback<Ppt>() {
            override fun areItemsTheSame(oldItem: Ppt, newItem: Ppt): Boolean =
                oldItem.pptId == newItem.pptId

            override fun areContentsTheSame(oldItem: Ppt, newItem: Ppt) =
                oldItem.pptId == newItem.pptId
                        && oldItem.pptUrl == newItem.pptUrl
                        && oldItem.pptStatus == newItem.pptStatus
        }
    }

}