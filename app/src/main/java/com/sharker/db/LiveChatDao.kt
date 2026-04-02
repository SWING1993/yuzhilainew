package com.sharker.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sharker.bean.LiveChatData

/**
 * @description:
 * @author:  79120
 * @date :   2021/4/7 15:49
 */
@Dao
interface LiveChatDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertData(vararg info: LiveChatData)

    @Query("SELECT * FROM liveChat")
    fun getData(): List<LiveChatData>?

    @Query("DELETE FROM livechat")
    fun clear()
}