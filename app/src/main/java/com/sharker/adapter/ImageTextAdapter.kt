package com.sharker.adapter

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.*
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.bean.ImageText
import com.sharker.util.ContextExt.width
import timber.log.Timber
import java.lang.ref.WeakReference

class ImageTextAdapter :
    ListAdapter<ImageText, ImageTextAdapter.Vh>(ImageTextDiffer()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.FrameLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val data = getItem(position) ?: return
        when (data.type) {
            "title" -> {
                Glide.with(holder.itemView.context).clear(holder.iv)
                holder.tv.textStyle = bold
                holder.tv.text = data.body
                holder.tv.textSize = 16F
                holder.tv.padding_top = 15
            }
            "text" -> {
                Glide.with(holder.itemView.context).clear(holder.iv)
                holder.tv.textStyle = normal
                holder.tv.text = data.body
                holder.tv.textSize = 13F
                holder.tv.padding_vertical = 10
            }
            "img" -> {
                try {
                    holder.iv.updateLayoutParams<ViewGroup.LayoutParams> {
                        height = if (data.imgWidth == null || data.imgHeight == null) {
                            wrap_content
                        } else {
                            val ratio: Float = data.imgWidth!!.toFloat() / data.imgHeight!!
                            (holder.itemView.context.width() / ratio).toInt()
                        }
                    }
                    Glide.with(holder.itemView.context)
                        .load(Constant.DOMAIN_URL.plus(data.body))
                        .placeholder(R.mipmap.icon_default_banner)
                        .error(R.mipmap.icon_default_banner)
                        .into(holder.iv)
                } catch (e: Exception) {
                    Timber.e(e)
                }
            }
            else -> {
                holder.tv.text = ""
                Glide.with(holder.itemView.context).clear(holder.iv)
            }
        }
    }

    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        val tv = root.TextView {
            layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
            line_space_extra = 8F.dp
            text_color_res = R.color.mine_shaft
        }
        val iv = root.ImageView {
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
            adjustViewBounds = true
            scaleType = scale_center_crop
        }
    }

    private var recyclerViewRef:WeakReference<RecyclerView>?=null

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        recyclerViewRef= WeakReference(recyclerView)
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        recyclerViewRef=null
    }

    fun canScrollVertical():Boolean{
        return recyclerViewRef?.get()?.canScrollVertically(1)?:false
    }
}