package com.sharker.adapter

import androidx.recyclerview.widget.DiffUtil
import com.sharker.bean.book.Book

class BookDifferCallback : DiffUtil.ItemCallback<Book>() {
    override fun areItemsTheSame(oldItem: Book, newItem: Book): Boolean {
        return oldItem.bookId == newItem.bookId
    }

    override fun areContentsTheSame(oldItem: Book, newItem: Book): Boolean {
        return oldItem.bookTitle == newItem.bookTitle
                && oldItem.bookSubtitle == newItem.bookSubtitle
                && oldItem.bookPrice == newItem.bookPrice
                && oldItem.bookSales == newItem.bookSales
    }
}