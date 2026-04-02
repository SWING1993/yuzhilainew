package com.sharker.ui.shop.adapter

import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.core.text.scale
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.onClick
import com.common.anko.span_format
import com.sharker.R
import com.sharker.adapter.BookDifferCallback
import com.sharker.bean.book.Book
import com.sharker.databinding.ItemBookBinding
import com.sharker.util.AppUtil
import com.sharker.util.NumberUtils
import splitties.systemservices.layoutInflater

class BookAdapter(private val event: (Book) -> Unit) :
    ListAdapter<Book, BookAdapter.Vh>(BookDifferCallback()) {
    inner class Vh(val vb: ItemBookBinding) : RecyclerView.ViewHolder(vb.root) {
        var currentBook:Book?=null
        init {
            itemView.onClick = {
                currentBook?.let(event)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(ItemBookBinding.inflate(parent.layoutInflater, parent, false))
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position) ?: return
        holder.currentBook=item
        Glide.with(holder.itemView.context)
            .load(AppUtil.unitUrl(item.bookImageList))
            .placeholder(R.mipmap.icon_default_book)
            .error(R.mipmap.icon_default_book)
            .into(holder.vb.iv)
        holder.vb.tvTitle.text = item.bookTitle
        holder.vb.tvSubtitle.text = item.bookSubtitle
        holder.vb.tvPrice.text = buildSpannedString {
            scale(0.7F) { append("￥ ") }
            append(NumberUtils.changeF2Y(item.bookPrice.toLong()))
        }
        holder.vb.tvTag.text = String.format(holder.itemView.context.getString(R.string.buy_people), item.bookSales)
    }
}