package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil

/**
 * @description:
 * @author: 79120
 * @date :   2021/3/8 15:22
 */
class CourseColumn (
    val columnType:Int = 0,
    val columnTitle: String? = null
){
    companion object{
        val differ=object : DiffUtil.ItemCallback<CourseColumn>() {
            override fun areItemsTheSame(oldItem: CourseColumn, newItem: CourseColumn): Boolean {
                return oldItem.columnTitle==newItem.columnTitle
            }

            override fun areContentsTheSame(oldItem: CourseColumn, newItem: CourseColumn): Boolean {
                return oldItem.columnType==newItem.columnType
            }
        }
    }
}