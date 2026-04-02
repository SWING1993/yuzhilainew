package com.sharker.adapter

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.corner
import com.common.anko.dp
import com.common.anko.gone
import com.common.anko.visible
import com.sharker.R
import com.sharker.bean.CourseData
import com.sharker.databinding.CellAudioListBinding

/**
 * @description:
 * @author:  79120
 * @date :   2022/3/14 12:48
 */
class MediaItemAdapter(
    private val itemClickEvent: (canPlay: Boolean, CourseData, playing: Boolean) -> Unit
) : ListAdapter<CourseData, MediaItemAdapter.Vh>(CourseData.differ) {
    private var access: Boolean = false
    private var playingIndex: Int = -1

    inner class Vh(val vb: CellAudioListBinding) : RecyclerView.ViewHolder(vb.root) {
        var item: CourseData? = null

        init {
            itemView.setOnClickListener {
                item?.let {
                    val canPlay = access || bindingAdapterPosition == 0
                    val playing = playingIndex == bindingAdapterPosition
                    itemClickEvent(canPlay, it, playing)
                }
            }
            vb.tryPlay.corner = 3.dp.toFloat()
        }
    }

    fun notifyAccess(flag: Boolean) {
        if (this.access == flag) return
        this.access = flag
        notifyItemChanged(0, Refresh_Trial)
    }

    fun submit(flag: Boolean, list: List<CourseData>?) {
        this.access = flag
        super.submitList(list)
    }

    fun notifyPlayingItem(current: Int) {
        if (playingIndex == current) return
        val origin = playingIndex
        playingIndex = current
        origin.takeIf { it != -1 }?.let { notifyItemChanged(it, Refresh_Playing) }
        current.takeIf { it != -1 }?.let { notifyItemChanged(it, Refresh_Playing) }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(CellAudioListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            when (payloads[0]) {
                Refresh_Playing ->
                    holder.vb.ivPlay.setImageResource(getPlayStateRes(position))
                /**如果没权限观看则第一节课显示试看*/
                Refresh_Trial ->
                    holder.vb.tryPlay.visibility = if (access || position != 0) gone else visible
            }
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position) ?: return
        holder.item = item
        holder.vb.tvSubtitle.text = DateUtils.formatElapsedTime(item.vodPlayInfo.duration.toLong())
        holder.vb.tvTitle.text = item.courseTitle
        /**如果没权限观看则第一节课显示试看*/
        holder.vb.tryPlay.visibility = if (access || position != 0) gone else visible
        holder.vb.ivPlay.setImageResource(getPlayStateRes(position))
    }

    private fun getPlayStateRes(position: Int): Int {
        return if (position != playingIndex)
            R.drawable.ic_voice_pause_list
        else R.drawable.ic_voice_playing_list
    }

    companion object {
        const val Refresh_Playing = 1
        const val Refresh_Trial = 2
    }
}