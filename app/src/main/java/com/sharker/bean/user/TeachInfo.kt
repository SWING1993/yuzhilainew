package com.sharker.bean.user

import java.io.Serializable




data class TeachInfo(

    val createTime: String,

    val id: String,

    val intro: String,

    val password: String,

    val status: Int,

    val title: String,

    val video: String,
    val cover: String,

    val vodPlayInfo: VodPlayInfo,
    val scale: String,
    val subject: String

):Serializable



data class VodPlayInfo(

    val duration: String,

    val hqPlayUrl: String,

    val mediaType: String,

    val sdPlayUrl: String
):Serializable