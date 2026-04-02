package com.sharker.db

import androidx.room.*
import com.sharker.bean.AlbumRecord

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/24 10:42
 */
@Dao
interface AlbumRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertData(vararg item: AlbumRecord)

    /**删某一项*/
    @Delete
    fun delete(vararg item: AlbumRecord)

    /**删全部*/
    @Query("DELETE FROM albumRecord")
    fun deleteAll()

    /**更改*/
    @Update
    fun update(vararg item: AlbumRecord)

    @Query("select * from albumRecord where albumId= :albumId ")
    fun getData(albumId: String): AlbumRecord?
}