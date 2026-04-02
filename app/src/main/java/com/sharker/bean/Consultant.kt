package com.sharker.bean

import android.os.Parcelable
import androidx.recyclerview.widget.DiffUtil
import kotlinx.parcelize.Parcelize
import java.util.*

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/22 17:11
 */
@Parcelize
class Consultant(
    var counselorId: Int = 0,
    var counselorCover: String? = null,
    var counselorName: String? = null,
    var counselorStatus: Int = 0,
    var counselorTitle: List<String>? = null,
    var createTime: String? = null,
    var counselorDesc: List<ImageText>? = null
) : Parcelable {

    companion object {
        val differ = object : DiffUtil.ItemCallback<Consultant>() {
            override fun areItemsTheSame(oldItem: Consultant, newItem: Consultant): Boolean {
                return oldItem.counselorId == newItem.counselorId
            }

            override fun areContentsTheSame(oldItem: Consultant, newItem: Consultant): Boolean {
                return Arrays.equals(
                    oldItem.counselorTitle?.toTypedArray(),
                    newItem.counselorTitle?.toTypedArray()
                )
                        && oldItem.counselorName == newItem.counselorName
                        && oldItem.counselorCover == newItem.counselorCover
            }
        }
    }
}