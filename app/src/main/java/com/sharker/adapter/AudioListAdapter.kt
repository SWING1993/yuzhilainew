package com.sharker.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.MediaItemData

/**
 * @description:
 * @author:  79120
 * @date :   2022/7/12 10:35
 */
class AudioListAdapter(private val event: (MediaItemData) -> Unit) :
    ListAdapter<MediaItemData, AudioListAdapter.Vh>(MediaItemData.diffCallback) {
    public var playingIndex: Int = -1
    var mOnItemSingleClickListener: ((mediaItemData: MediaItemData,position:Int) -> Unit)? = null
    fun notifyPlayingItem(current: Int) {
        if (playingIndex == current) return
        val origin = playingIndex
        playingIndex = current
        origin.takeIf { it != -1 }?.let { notifyItemChanged(it, Refresh_Playing) }
        current.takeIf { it != -1 }?.let { notifyItemChanged(it, Refresh_Playing) }
    }

    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        val tv: TextView
        val iv: ImageView
        var mediaItem: MediaItemData? = null

        init {
            root.also {
                it.layoutParams = ViewGroup.LayoutParams(match_parent, 50.dp)
                it.onClick = {
                    mediaItem?.let(event)
                }

                tv = it.TextView {
                    layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also { lp ->
                        lp.gravity = gravity_left or gravity_center_vertical
                        lp.marginStart = 20.dp
                    }
                    textSize = 15F
                }
                iv = it.ImageView {
                    layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also { lp->
                        lp.gravity = gravity_right or gravity_center_vertical
                        lp.marginEnd = 20.dp
                    }
                    src = R.mipmap.icon_voice_playing
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(FrameLayout(parent.context))
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            if (playingIndex == position) {
                holder.tv.text_color_res = R.color.main_color
                holder.iv.visibility = visible
            } else {
                holder.tv.text_color_res = R.color.mine_shaft
                holder.iv.visibility = gone
            }
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position) ?: return
        holder.mediaItem = item
        if (item.title.isNullOrEmpty()){
            holder.tv.text = "第${position}节"
        }else{
            holder.tv.text = item.title
        }

        if (playingIndex == position) {
            holder.tv.text_color_res = R.color.main_color
            holder.iv.visibility = visible
        } else {
            holder.tv.text_color_res = R.color.mine_shaft
            holder.iv.visibility = gone
        }
        holder.itemView.setOnClickListener {

            mOnItemSingleClickListener?.invoke(item,position)
        }

    }
    fun setOnItemSingleClickListener(block: (mediaItemData: MediaItemData,position:Int) -> Unit) {
        mOnItemSingleClickListener = block
    }
    companion object {
        const val Refresh_Playing = 1
    }
}