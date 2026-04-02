package com.sharker.bean

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/4 14:15
 */
class NoteByCourse(val courseId: Int) {
    var courseTitle: String? = null
    var noteList: MutableList<Note> = mutableListOf()
}