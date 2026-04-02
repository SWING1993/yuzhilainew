package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/4 17:11
 */
class NoteForAdapter(var courseTitle: String?, note: Note?) {
    var courseId: Int? = note?.courseId
    var noteId: String? = note?.noteId
    var userId: String? = note?.userId
    var albumId: String? = note?.albumId
    var noteContent: String? = note?.noteContent
    var createTime: String? = note?.createTime
    var updateTime: String? = note?.updateTime

    companion object {
        val differ = object : DiffUtil.ItemCallback<NoteForAdapter>() {
            override fun areItemsTheSame(
                oldItem: NoteForAdapter,
                newItem: NoteForAdapter
            ): Boolean {
                return oldItem.albumId == newItem.albumId
                        && oldItem.courseId == newItem.courseId
                        && oldItem.noteId == newItem.noteId
            }

            override fun areContentsTheSame(
                oldItem: NoteForAdapter,
                newItem: NoteForAdapter
            ): Boolean {
                return oldItem.courseTitle == newItem.courseTitle
                        && oldItem.noteContent == newItem.noteContent
                        && oldItem.createTime == newItem.createTime
            }
        }
    }
}