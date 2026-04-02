package com.sharker.bean

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.sharker.bean.interpretBook.InterperBookDetails


import com.sharker.db.CourseTeachDataConvert

@Entity(tableName = "albumRecordTeach")
@TypeConverters(CourseTeachDataConvert::class)
data class AlbumRecordTeach (
    @PrimaryKey(autoGenerate = false)
    val albumId: String,
    val lastTeach: InterperBookDetails.TeachVideo
)


