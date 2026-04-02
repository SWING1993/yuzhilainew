package com.sharker.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sharker.bean.AlbumRecordTeach

@Dao
interface AlbumRecordTeachDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertData(vararg item: AlbumRecordTeach)

    /**删某一项*/
    @Delete
    fun delete(vararg item: AlbumRecordTeach)

    /**删全部*/
    @Query("DELETE FROM albumRecordTeach")
    fun deleteAll()

    /**更改*/
    @Update
    fun update(vararg item: AlbumRecordTeach)

    @Query("select * from albumRecordTeach where albumId= :albumId ")
    fun getData(albumId: String): AlbumRecordTeach?
}