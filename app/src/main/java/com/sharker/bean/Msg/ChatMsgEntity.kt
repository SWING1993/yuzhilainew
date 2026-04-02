package com.sharker.bean.Msg

data class ChatMsgEntity(
    val current: Int,
    val records: List<Record>,
    val size: Int,
    val total: Int
)

data class Record(
    val createTime: String,
    val msg: String,
    val msgId: String,
    val userNickname: String
)