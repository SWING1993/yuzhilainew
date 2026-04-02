package com.sharker.ui.shop.adapter

import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.updateLayoutParams
import com.sharker.bean.book.BookImageDesc
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.width
import splitties.views.dsl.core.imageView
import splitties.views.dsl.core.matchParent
import splitties.views.dsl.core.wrapContent

class BookDetailAdapter(private val data: List<BookImageDesc>?) :
    RecyclerView.Adapter<BookDetailAdapter.Vh>() {
    private var screenWidth: Int = 0

    inner class Vh(val view: ImageView) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        if (screenWidth == 0) screenWidth = parent.context.width()
        return Vh(parent.imageView {
            layoutParams = ViewGroup.LayoutParams(matchParent, wrapContent)
            contentDescription = null
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_XY
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = data?.getOrNull(position) ?: return
        holder.view.updateLayoutParams<ViewGroup.LayoutParams> {
            if (item.imageHeight != 0) {
                val ratio = item.imageWidth.toFloat() / item.imageHeight
                if (screenWidth != 0) {
                    height = (screenWidth / ratio).toInt()
                }
            }
        }
        Glide.with(holder.view)
            .load(AppUtil.unitUrl(item.imageUrl))
            .into(holder.view)
    }

    override fun getItemCount(): Int {
        return data?.size ?: 0
    }
}