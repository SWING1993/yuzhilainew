package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil

data class SpellGroupEntity(
    val createTime: String?,
    val currentMemberCount: Int?,
    val expiredTime: String?,
    val finishTime: String?,
    val fullTime: String?,
    val groupId: String?,
    val groupMemberCount: Int?,
    val groupStatus: Int?,
    val groupUrl: String?,
    val lectureId: Int?,
    val lectureInfo: SpellGroupLectureInfo?
){

    companion object {
        val differ = object : DiffUtil.ItemCallback<SpellGroupEntity>() {
            override fun areItemsTheSame(oldItem: SpellGroupEntity, newItem: SpellGroupEntity): Boolean {
                return oldItem.groupId == newItem.groupId
            }

            override fun areContentsTheSame(
                oldItem: SpellGroupEntity,
                newItem: SpellGroupEntity
            ): Boolean {
                return oldItem.createTime == newItem.createTime
                        && oldItem.currentMemberCount == newItem.currentMemberCount
                        && oldItem.expiredTime == newItem.expiredTime
                        && oldItem.groupStatus == newItem.groupStatus
                        && oldItem.groupUrl == newItem.groupUrl

            }
        }
    }
}



data class SpellGroupLectureInfo(
    val endTime: String?,
    val groupDays: Int?,
    val groupEndTime: String?,
    val groupMemberCount: Int?,
    val groupPrice: Int?,
    val groupStartTime: String?,
    val lectureCover: String?,
    val lectureDesc: String?,
    val lectureId: Int?,
    val lecturePrice: Int?,
    val lectureTitle: String?,
    val startTime: String?
)