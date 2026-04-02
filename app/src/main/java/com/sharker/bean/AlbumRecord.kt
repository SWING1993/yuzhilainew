package com.sharker.bean

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.sharker.db.CourseDataConvert

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/24 10:31
 */
@Entity(tableName = "albumRecord")
@TypeConverters(CourseDataConvert::class)
data class AlbumRecord(
    @PrimaryKey(autoGenerate = false)
    val albumId: String,
    val last: CourseData
)