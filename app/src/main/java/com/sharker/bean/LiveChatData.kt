package com.sharker.bean

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.sharker.bean.live.ChatEntity
import com.sharker.db.ChatDataConvert

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/31 14:25
 */
@Entity(tableName = "liveChat")
@TypeConverters(ChatDataConvert::class)
data class LiveChatData(
    @PrimaryKey(autoGenerate = false)
    val roomId: String,
    val chat: List<ChatEntity>,
    val heart: Int
)