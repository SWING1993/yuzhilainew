package com.sharker.ui.live.adapter

import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.ImageView
import com.common.anko.dp
import com.common.anko.scale_center_crop
import com.sharker.bean.LiveFloatingButton
import com.sharker.util.AppUtil

/**
 * @description:
 * @author: 79120
 * @date :   2021/12/9 13:22
 */
class FloatingButtonAdapter(private val block:(LiveFloatingButton)->Unit) :
    ListAdapter<LiveFloatingButton, FloatingButtonAdapter.Vh>(DifferCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.ImageView(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(50.dp, 50.dp)
            scaleType = scale_center_crop
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position)
        holder.current=item
        Glide.with(holder.itemView.context)
            .load(AppUtil.unitUrl(item.buttonImg))
            .into(holder.itemView as ImageView)
    }

    inner class Vh(root: ImageView) : RecyclerView.ViewHolder(root){
         var current:LiveFloatingButton?=null

        init {
            root.setOnClickListener{ current?.let(block) }
        }

    }

    class DifferCallback : DiffUtil.ItemCallback<LiveFloatingButton>() {
        override fun areItemsTheSame(
            oldItem: LiveFloatingButton,
            newItem: LiveFloatingButton
        ): Boolean {
            return oldItem.redirectUrl == newItem.redirectUrl
        }

        override fun areContentsTheSame(
            oldItem: LiveFloatingButton,
            newItem: LiveFloatingButton
        ): Boolean {
            return oldItem.buttonImg == newItem.buttonImg
        }
    }
}