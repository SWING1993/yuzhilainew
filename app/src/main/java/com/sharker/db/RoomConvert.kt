package com.sharker.db

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.sharker.bean.*
import com.sharker.bean.book.BookImageDesc
import com.sharker.bean.interpretBook.InterperBookDetails

import com.sharker.bean.live.ChatEntity

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/18 11:28
 */
class StringConvert {
    @TypeConverter
    fun toList(data: String): List<String>? = try {
        Gson().fromJson(data, Array<String>::class.java).toList()
    } catch (e: Exception) {
        null
    }

    @TypeConverter
    fun toString(data: List<String>): String = Gson().toJson(data)
}

class BookDescConvert {
    @TypeConverter
    fun toList(data: String): List<BookImageDesc>? = try {
        Gson().fromJson(data, Array<BookImageDesc>::class.java).toList()
    } catch (e: Exception) {
        null
    }

    @TypeConverter
    fun toString(data: List<BookImageDesc>): String = Gson().toJson(data)
}

class CourseTeachDataConvert {
    @TypeConverter
    fun toData(data: String): InterperBookDetails.TeachVideo? = try {
        Gson().fromJson(data, InterperBookDetails.TeachVideo::class.java)
    } catch (e: Exception) {
        null
    }

    @TypeConverter
    fun toString(data: InterperBookDetails.TeachVideo): String = Gson().toJson(data)
}

class CourseDataConvert {
    @TypeConverter
    fun toData(data: String): CourseData? = try {
        Gson().fromJson(data, CourseData::class.java)
    } catch (e: Exception) {
        null
    }

    @TypeConverter
    fun toString(data: CourseData): String = Gson().toJson(data)
}

class ChatDataConvert {
    @TypeConverter
    fun toList(data: String): List<ChatEntity>? = try {
        Gson().fromJson(data, Array<ChatEntity>::class.java).toList()
    } catch (e: Exception) {
        null
    }

    @TypeConverter
    fun toString(data: List<ChatEntity>): String = Gson().toJson(data)
}
