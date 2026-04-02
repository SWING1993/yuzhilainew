package com.sharker.db

import androidx.room.*
import com.sharker.bean.book.Book

/**
 * @description:
 * @author:  79120
 * @date :   2021/3/29 17:05
 */
@Dao
interface CartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertData(vararg item: Book)

    /**删某一项*/
    @Delete
    fun delete(vararg item: Book)

    /**删全部*/
    @Query("DELETE FROM bookCart")
    fun deleteAll()

    /**更改*/
    @Update
    fun update(vararg item: Book)

    @Query("select * from bookCart")

    fun getData(): List<Book>?
}