package com.sharker.bean.book

import android.os.Parcelable
import androidx.recyclerview.widget.DiffUtil
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.sharker.db.BookDescConvert
import com.sharker.db.StringConvert
import kotlinx.parcelize.Parcelize

@Entity(tableName = "bookCart")
@Parcelize
@TypeConverters(StringConvert::class, BookDescConvert::class)
data class Book(
    @PrimaryKey(autoGenerate = false)
    val bookId: Long,
    var bookCreateTime: String?,
    var bookImageList: String?,
    var bookImageOrder: String?,
    var bookPrice: Int,
    var bookPriceOriginal: Int,
    var bookSort: Int,
    var bookSales: Int,
    var bookStatus: Int,//0-下架中，1-正常，2-只展示不售卖
    var bookSubtitle: String?,
    var bookTitle: String?,
    var bookType: Int,
    var bannedReason: String?,//限售原因
    var bookImageCover: List<String>?,
    var bookImageDesc: List<BookImageDesc>?,
    /**自定义，购买数量*/
    var quantity: Int = 0,

    /**自定义，购物车是否勾选*/
    var checked: Boolean
) : Parcelable {
    companion object {
        val differ = object : DiffUtil.ItemCallback<Book>() {
            override fun areItemsTheSame(oldItem: Book, newItem: Book): Boolean {
                return oldItem.bookId == newItem.bookId
            }

            override fun areContentsTheSame(oldItem: Book, newItem: Book): Boolean {
                return oldItem.bookImageCover == newItem.bookImageCover
                        && oldItem.bookTitle == newItem.bookTitle
                        && oldItem.bookSubtitle == newItem.bookSubtitle
                        && oldItem.bookPrice == newItem.bookPrice
                        && oldItem.quantity == newItem.quantity
                        && oldItem.checked == newItem.checked
            }

        }
        const val BOOK_OUT_OF_SALE = 0
        const val BOOK_NORMAL = 1
        const val BOOK_SHOW_ONLY = 2
    }
}