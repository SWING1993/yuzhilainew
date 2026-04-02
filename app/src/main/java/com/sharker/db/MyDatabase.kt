package com.sharker.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sharker.bean.AlbumRecord
import com.sharker.bean.AlbumRecordTeach
import com.sharker.bean.KeywordRecord
import com.sharker.bean.LiveChatData
import com.sharker.bean.book.Book


/**
 * @description:
 * @author:  79120
 * @date :   2021/3/22 16:47
 */
@Database(
    entities = [KeywordRecord::class, LiveChatData::class, Book::class, AlbumRecord::class, AlbumRecordTeach::class  ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun keywordDao(): KeywordDao

    abstract fun liveChatDao(): LiveChatDao

    abstract fun shoppingCartDao(): CartDao

    abstract fun albumRecordDao(): AlbumRecordDao

    abstract fun albumRecordTeachDao(): AlbumRecordTeachDao
}