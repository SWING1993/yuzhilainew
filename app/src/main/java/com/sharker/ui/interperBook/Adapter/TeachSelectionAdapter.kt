package com.sharker.ui.interperBook.Adapter

import android.R
import android.graphics.Color
import android.text.format.DateUtils
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ProgressBar
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.FrameLayout
import com.common.anko.TextView
import com.common.anko.dp
import com.common.anko.drawable_padding
import com.common.anko.drawable_start
import com.common.anko.ellipsize_end
import com.common.anko.gone
import com.common.anko.gravity_bottom
import com.common.anko.gravity_center
import com.common.anko.gravity_right
import com.common.anko.gravity_top
import com.common.anko.margin_horizontal
import com.common.anko.margin_top
import com.common.anko.match_parent
import com.common.anko.onClick
import com.common.anko.text_color_res
import com.common.anko.visible
import com.common.anko.wrap_content


import com.sharker.bean.interpretBook.InterperBookDetails
import com.sharker.util.ContextExt.color
import com.sharker.util.ContextExt.drawable

class TeachSelectionAdapter(private val event: (InterperBookDetails.TeachVideo) -> Unit) :
    ListAdapter<InterperBookDetails.TeachVideo, TeachSelectionAdapter.Vh>(InterperBookDetails.TeachVideo.differ) {
    private var access: Boolean = false
    private var playingIndex: Int = -1

    fun notifyPlayingItem(current: Int) {
        if (playingIndex == current) return
        val origin = playingIndex
        playingIndex = current
        origin.takeIf { it != -1 }?.let { notifyItemChanged(it, REFRESH_SELECT) }
        current.takeIf { it != -1 }?.let { notifyItemChanged(it, REFRESH_SELECT) }
    }

    fun notifyAccess(flag: Boolean) {
        if (this.access == flag) return
        this.access = flag
        notifyItemChanged(0, REFRESH_TRIAL)
    }

    fun notifyPlayingPosition(progress: Float) {
        if (playingIndex in 0 until itemCount) {
            getItem(playingIndex).takeIf {
                it.vodPlayInfo.duration != 0F
            }?.let {
                it.playProgress = progress
                notifyItemChanged(playingIndex, REFRESH_PROGRESS)
            }
        }
    }

    fun submitList(flag: Boolean, list: List<InterperBookDetails.TeachVideo>?) {
        this.access = flag
        super.submitList(list)
    }

    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        var currentData: InterperBookDetails.TeachVideo? = null
        val pb = ProgressBar(root.context, null, R.attr.progressBarStyleHorizontal).apply {
            layoutParams = ViewGroup.LayoutParams(match_parent, 60.dp)
            max = 1000
            progressDrawable = null
            root.addView(this)
        }

        val tvName = root.TextView {
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
            margin_horizontal = 8
            margin_top = 8
            maxLines = 1
            ellipsize = ellipsize_end
            text_color_res = com.sharker.R.color.mine_shaft
            textSize = 13F
        }

        val tvState = root.TextView {
            layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also { param ->
                param.bottomMargin = 8.dp
                param.gravity = gravity_bottom
                param.marginStart = 8.dp
            }
            drawable_padding = 6
            text = context.getString(com.sharker.R.string.playing)
            textSize = 10F
            text_color_res = com.sharker.R.color.mine_shaft
            visibility = gone
            drawable_start = com.sharker.R.drawable.ic_playing_progress
        }

        val tvDuration = root.TextView {
            layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also { param ->
                param.bottomMargin = 8.dp
                param.marginEnd = 8.dp
                param.gravity = gravity_bottom or gravity_right
            }
            text_color_res = com.sharker.R.color.mine_shaft
            textSize = 12F
        }

        val tvTry = root.TextView {
            layoutParams = FrameLayout.LayoutParams(26.dp, 16.dp).also { param ->
                param.gravity = gravity_top or gravity_right
                param.marginEnd= (-5).dp
                param.topMargin=(-5).dp
            }
            setBackgroundResource(com.sharker.R.drawable.bg_e60012_radius_5_5_0_5)
            text_color_res = com.sharker.R.color.mine_shaft
            gravity = gravity_center
            text = context.getString(com.sharker.R.string.try_play)
            setTextColor(Color.WHITE)
            textSize = 9F
        }

        init {
            itemView.onClick = {
                currentData?.let(event)
            }
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        println("gggggggggggggggccccccc"+access)
        val item = getItem(position) ?: return
        holder.currentData = item
        holder.tvTry.visibility = if (access||position!=0) gone else visible
        holder.tvState.visibility = if (playingIndex == position) View.VISIBLE else View.GONE
        holder.tvName.text = item.title
        holder.pb.progress = (item.playProgress * 1000).toInt()
        holder.pb.progressDrawable = if (playingIndex == position) {
            holder.pb.context.drawable(com.sharker.R.drawable.bg_pb_video_item_playing)
        } else {
            holder.pb.context.drawable(com.sharker.R.drawable.bg_pb_video_item_normal)
        }
        if (item.status == 1) {
            holder.tvDuration.text = DateUtils.formatElapsedTime(
                item.vodPlayInfo.duration.toLong()
            )
            holder.tvDuration.setTextColor(holder.tvDuration.context.color(com.sharker.R.color.mine_shaft))
            holder.tvName.setTextColor(holder.tvName.context.color(com.sharker.R.color.mine_shaft))
        } else {
            holder.tvDuration.text = holder.tvDuration.context.getString(com.sharker.R.string.to_be_updated)
            holder.tvDuration.setTextColor(holder.tvDuration.context.color(com.sharker.R.color.color909090))
            holder.tvName.setTextColor(holder.tvName.context.color(com.sharker.R.color.color909090))
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        println("ggggggggggggggg"+access)
        if (payloads.isNotEmpty()) {
            when (payloads[0]) {
                REFRESH_SELECT -> {
                    holder.pb.progressDrawable = if (playingIndex == position) {
                        holder.pb.context.drawable(com.sharker.R.drawable.bg_pb_video_item_playing)
                    } else {
                        holder.pb.context.drawable(com.sharker.R.drawable.bg_pb_video_item_normal)
                    }
                    holder.tvState.visibility =
                        if (playingIndex == position) View.VISIBLE else View.GONE
                }
                REFRESH_PROGRESS -> {
                    holder.pb.progress =
                        (getItem(position).playProgress * 1000).toInt()
                }
                REFRESH_TRIAL -> {
                    println("gggggggggggggggaaa"+access)
                    holder.tvTry.visibility = if (access||position!=0) gone else visible
                }
            }
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.FrameLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
            clipChildren=false
        })
    }

    override fun getItemViewType(position: Int): Int {
        return VIEW_TYPE
    }

    companion object {
        const val VIEW_TYPE = 0x005
        const val REFRESH_PROGRESS = 1
        const val REFRESH_SELECT = 2
        const val REFRESH_TRIAL = 3
    }
}