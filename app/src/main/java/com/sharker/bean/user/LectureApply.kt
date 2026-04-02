package com.sharker.bean.user

import android.annotation.SuppressLint
import android.os.Parcel
import android.os.Parcelable
import androidx.recyclerview.widget.DiffUtil
import androidx.room.Entity
import androidx.room.TypeConverters
import com.sharker.bean.book.Book
import com.sharker.db.BookDescConvert
import com.sharker.db.StringConvert
import kotlinx.parcelize.Parcelize

@Parcelize
data class LectureApply(
    val applyFee: String?,
    val applyTime: String?,
    val groupLeaderTel: String?,
    val groupMemberTel: String?,
    val groupMode: Boolean?,
    val lectureTitle: String?,
    val userTel: String?
) : Parcelable {

    companion object {
        val differ = object : DiffUtil.ItemCallback<LectureApply>() {
            override fun areItemsTheSame(oldItem: LectureApply, newItem: LectureApply): Boolean {
                return oldItem.userTel == newItem.userTel
            }

            override fun areContentsTheSame(oldItem: LectureApply, newItem: LectureApply): Boolean {
                return oldItem.applyFee == newItem.applyFee
                        && oldItem.applyTime == newItem.applyTime
                        && oldItem.groupLeaderTel == newItem.groupLeaderTel
                        && oldItem.groupMemberTel == newItem.groupMemberTel
                        && oldItem.groupMode == newItem.groupMode
                        && oldItem.lectureTitle == newItem.lectureTitle
            }

        }

    }



}