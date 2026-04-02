package com.sharker.bean.interpretBook

import android.os.Parcelable
import androidx.recyclerview.widget.DiffUtil
import kotlinx.android.parcel.Parcelize

@Parcelize
data class BookTeachBean(
    val createTime: String,
    val id: Int,
    val interpretBookCover: String,
    val interpretBookTitle: String,
    val interpretId: Int,
    val progress: Double,
    val userId: String,
    val videoId: Int,
    val videoNo: Int,
    val videoSum: Int
): Parcelable {

    companion object {
        val differ = object : DiffUtil.ItemCallback<BookTeachBean>() {
            override fun areItemsTheSame(oldItem: BookTeachBean, newItem: BookTeachBean): Boolean {
                return oldItem.interpretId == newItem.interpretId
            }

            override fun areContentsTheSame(
                oldItem: BookTeachBean,
                newItem: BookTeachBean
            ): Boolean {
                return oldItem.id == newItem.id
                        && oldItem.interpretBookCover == newItem.interpretBookCover
                        && oldItem.interpretBookTitle == newItem.interpretBookTitle
                        && oldItem.progress == newItem.progress
                        && oldItem.createTime == newItem.createTime

            }
        }
    }


}




