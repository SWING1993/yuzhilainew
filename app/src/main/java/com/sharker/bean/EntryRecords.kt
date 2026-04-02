package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil


data class EntryRecords(
    val applyFee: String?,
    val applyId: Int?,
    val applyOrderUrl: String?,
    val applyStatus: Int?,
    val createTime: String?,
    val groupId: Int?,
    val groupMode: Boolean?,
    val groupRole: Int?,
    val lectureInfo: LectureInfo?
) {

    companion object {
        val differ = object : DiffUtil.ItemCallback<EntryRecords>() {
            override fun areItemsTheSame(oldItem: EntryRecords, newItem: EntryRecords): Boolean {
                return oldItem.applyId == newItem.applyId
            }

            override fun areContentsTheSame(
                oldItem: EntryRecords,
                newItem: EntryRecords
            ): Boolean {
                return oldItem.lectureInfo == newItem.lectureInfo
                        && oldItem.applyFee == newItem.applyFee
                        && oldItem.applyStatus == newItem.applyStatus
                        && oldItem.groupMode == newItem.groupMode
                        && oldItem.createTime == newItem.createTime

            }
        }
    }
}
data class LectureInfo(
    val endTime: String?,
    val groupDays: Int?,
    val groupEndTime: String?,
    val groupMemberCount: Int?,
    val groupPrice: String?,
    val groupStartTime: String?,
    val lectureCover: String?,
    val lectureId: Int?,
    val lecturePrice: Int?,
    val lectureTitle: String?,
    val startTime: String?

) {


}