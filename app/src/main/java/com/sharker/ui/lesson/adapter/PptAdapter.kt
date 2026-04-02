package com.sharker.ui.lesson.adapter

import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.common.anko.ImageView
import com.common.anko.onClick
import com.common.anko.scale_fit_xy
import com.sharker.R
import com.sharker.adapter.StringDifferCallback
import com.sharker.util.AppUtil

class PptAdapter(
    private val screenWidth: Int,
    private val event: (String) -> Unit
) : ListAdapter<String, PptAdapter.Vh>(StringDifferCallback()) {
    override fun getItemViewType(position: Int): Int {
        return VIEW_TYPE
    }

    inner class Vh(val iv: ImageView) : RecyclerView.ViewHolder(iv) {
        var currentData: String? = null

        init {
            itemView.onClick = {
                currentData?.let(event)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(
            parent.ImageView(autoAdd = false) {
                layoutParams = ViewGroup.LayoutParams(screenWidth, screenWidth * 9 / 16)
                scaleType = scale_fit_xy
                transitionName = context.getString(R.string.share_anim_transition1)
            })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val current = AppUtil.unitUrl(getItem(position))
        holder.currentData = current
        //图片过大，优化加载
        Glide.with(holder.itemView.context)
            .load(current)
            .placeholder(R.mipmap.icon_default_banner)
            .error(R.mipmap.icon_default_banner)
            .format(DecodeFormat.PREFER_RGB_565)
            .into(holder.iv)
    }

    companion object {
        const val VIEW_TYPE = 0x006
    }
}