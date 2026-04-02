package com.sharker.bean

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/4 14:18
 */
class Note(
    val noteId: String,
    val courseId: Int,
    val albumId: String
) {
    var userId: String? = null
    var noteContent: String? = null
    var createTime: String? = null
    var updateTime: String? = null
}