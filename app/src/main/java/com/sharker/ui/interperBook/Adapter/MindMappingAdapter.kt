package com.sharker.ui.interperBook.Adapter

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.FrameLayout
import com.common.anko.ImageView
import com.common.anko.TextView
import com.common.anko.bold
import com.common.anko.dp
import com.common.anko.gone
import com.common.anko.gravity_center
import com.common.anko.line_space_extra
import com.common.anko.margin_top
import com.common.anko.match_parent
import com.common.anko.normal
import com.common.anko.padding_top
import com.common.anko.padding_vertical
import com.common.anko.scale_center_crop
import com.common.anko.scale_fit_center
import com.common.anko.textStyle
import com.common.anko.text_color_res
import com.common.anko.updateLayoutParams
import com.common.anko.vector_src
import com.common.anko.visible
import com.common.anko.wrap_content
import com.sharker.R
import com.sharker.adapter.ImageTextDiffer
import com.sharker.app.Constant
import com.sharker.bean.ImageText
import com.sharker.image.loader.GlideBlurTransformation
import com.sharker.image.loader.ImageLoaderImpl
import com.sharker.image.loader.ImageLoaderOptions
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.width
import splitties.dimensions.dp
import splitties.views.padding
import timber.log.Timber
import java.lang.ref.WeakReference

class MindMappingAdapter : ListAdapter<ImageText, MindMappingAdapter.Vh>(ImageTextDiffer()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.FrameLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
            margin_top = 6
        })
    }

    var isHasPurchased: Boolean = false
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

                    if (isHasPurchased) {
                        holder.ivLock.visibility = gone

                        ImageLoaderImpl().loadImage(
                            holder.itemView.context,
                            AppUtil.unitUrl(data.body),
                            ImageLoaderOptions.Builder()
                                .placeholder(R.mipmap.icon_default_history)
                                .error(R.mipmap.icon_default_history)
                                .build())
                            .into(holder.iv)
                    }else {
                        holder.ivLock.visibility = visible
                        ImageLoaderImpl().loadImage(
                            holder.itemView.context,
                            AppUtil.unitUrl(data.body),
                            ImageLoaderOptions.Builder()
                                .placeholder(R.mipmap.icon_default_history)
                                .error(R.mipmap.icon_default_history)
                                .blur(100)
                                .build())
                                .into(holder.iv)
                    }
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

    fun isHasPurchased(isHasPurchased: Boolean) {
        this.isHasPurchased = isHasPurchased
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
        val ivLock = root.ImageView {
            layoutParams = FrameLayout.LayoutParams(30.dp, 30.dp).also {
                it.gravity = gravity_center
            }
            padding = dp(2)
            scaleType = scale_fit_center
            vector_src = R.drawable.ic_book_lock
            visibility = View.GONE
            contentDescription = null
        }
    }

    private var recyclerViewRef: WeakReference<RecyclerView>? = null

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        recyclerViewRef = WeakReference(recyclerView)
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        recyclerViewRef = null
    }

    fun canScrollVertical(): Boolean {
        return recyclerViewRef?.get()?.canScrollVertically(1) ?: false
    }
}