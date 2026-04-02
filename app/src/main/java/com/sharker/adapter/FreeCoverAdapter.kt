package com.sharker.adapter

import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.*
import com.sharker.R

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/20 11:02
 */
class FreeCoverAdapter(private val event: () -> Unit) :
    RecyclerView.Adapter<FreeCoverAdapter.Vh>() {
    private var data: String? = null

    inner class Vh(view: ImageView) : RecyclerView.ViewHolder(view) {
        init {
            itemView.onClick = { event() }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.ImageView(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, 125.dp)
            scaleType = scale_fit_xy
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        Glide.with(holder.itemView.context)
            .load(data)
            .placeholder(R.mipmap.icon_default_free)
            .error(R.mipmap.icon_default_free)
            .transform(RoundedCorners(5.dp))
            .into(holder.itemView as ImageView)
    }

    override fun getItemCount(): Int = 1

    fun submit(data: String?) {
        this.data = data
        notifyItemChanged(0)
    }
}