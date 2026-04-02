package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "searchRecord")
data class KeywordRecord(
    @PrimaryKey(autoGenerate = false)
    val keyword: String,
) {
    companion object {
        class KeywordDifferCallback : DiffUtil.ItemCallback<KeywordRecord>() {

            override fun areItemsTheSame(oldItem: KeywordRecord, newItem: KeywordRecord): Boolean {
                return oldItem.keyword == newItem.keyword
            }

            override fun areContentsTheSame(
                oldItem: KeywordRecord,
                newItem: KeywordRecord
            ): Boolean {
                return oldItem.keyword == newItem.keyword
            }
        }
    }
}