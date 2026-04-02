package com.sharker.bean.lecture

import androidx.recyclerview.widget.DiffUtil
import com.sharker.bean.TrainCourse

data class LectureEntity(
    val applyStatus: String,
    val createTime: String,
    val endTime: String,
    val lectureCover: String,
    val lectureDesc: String,
    val lectureId: String,
    val lecturePrice: String,
    val lectureTitle: String,
    val lectureUrl: String,
    val startTime: String
){
    companion object{
        val differ=object : DiffUtil.ItemCallback<LectureEntity>() {
            override fun areItemsTheSame(oldItem: LectureEntity, newItem: LectureEntity): Boolean {
                return oldItem.lectureId == newItem.lectureId
            }

            override fun areContentsTheSame(oldItem: LectureEntity, newItem: LectureEntity): Boolean {
                return oldItem.lectureTitle == newItem.lectureTitle
                        && oldItem.lectureDesc == newItem.lectureDesc
                        && oldItem.applyStatus == newItem.applyStatus
                        && oldItem.lectureCover == newItem.lectureCover
            }
        }
    }
}
//
//data class Record(
//    val createTime: String,
//    val endTime: String,
//    val lectureCover: String,
//    val lectureDesc: String,
//    val lectureId: String,
//    val lecturePrice: String,
//    val lectureStatus: String,
//    val lectureTitle: String,
//    val payMode: List<String>,
//    val roomTypeList: List<String>,
//    val startTime: String,
//    val trafficHubList: List<String>
//)
