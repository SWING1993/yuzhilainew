package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/22 17:19
 */
class TrainCourse {
    var trainingId: Int=0
    var trainingCover: String? = null
    var trainingSubtitle: String? = null
    var trainingTitle: String? = null
    var trainingUrl: String? = null
    var trainingPrice: Int = 0
    var trainingStatus: Int = 0
    var trainingVideo: String? = null
    var deposit: Boolean = false
    var createTime: String? = null
    var trainingDesc: List<ImageText>? = null

    companion object{
        val differ=object : DiffUtil.ItemCallback<TrainCourse>() {
            override fun areItemsTheSame(oldItem: TrainCourse, newItem: TrainCourse): Boolean {
                return oldItem.trainingId == newItem.trainingId
            }

            override fun areContentsTheSame(oldItem: TrainCourse, newItem: TrainCourse): Boolean {
                return oldItem.trainingTitle == newItem.trainingTitle
                        && oldItem.trainingSubtitle == newItem.trainingSubtitle
                        && oldItem.trainingCover == newItem.trainingCover
                        && oldItem.trainingPrice == newItem.trainingPrice
            }
        }
    }
}