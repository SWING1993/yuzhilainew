package com.sharker.db

import androidx.room.*
import com.sharker.bean.KeywordRecord

/**
 * @description:
 * @author:  79120
 * @date :   2021/3/29 17:05
 */
@Dao
interface KeywordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
     fun insertData(keyword: KeywordRecord)

    @Query("select * from searchRecord")
     fun getData(): List<KeywordRecord>?

    /**删某一项*/
    @Delete
     fun delete(vararg item: KeywordRecord)

    @Query("delete from searchRecord")
     fun deleteAll()
}