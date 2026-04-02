package com.sharker.bean

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/4 14:13
 */
class NoteByAlbum(val albumId: String) {
    var albumTitle: String? = null
    var albumSubtitle: String? = null
    var albumCover: String? = null
    var courseList: MutableList<NoteByCourse>? = null
}