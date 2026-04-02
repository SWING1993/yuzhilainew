package com.sharker.adapter

import android.graphics.Color
import android.text.format.DateUtils
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ProgressBar
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.CourseData
import com.sharker.util.ContextExt.color
import com.sharker.util.ContextExt.drawable

/**
 * @description:
 * @author:  79120
 * @date :   2021/2/6 23:17
 */
class CourseSelectionAdapter(private val event: (CourseData) -> Unit) :
    ListAdapter<CourseData, CourseSelectionAdapter.Vh>(CourseData.differ) {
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
                it.coursePlayProgress = progress
                notifyItemChanged(playingIndex, REFRESH_PROGRESS)
            }
        }
    }

    fun submitList(flag: Boolean, list: List<CourseData>?) {
        this.access = flag
        super.submitList(list)
    }

    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        var currentData: CourseData? = null
        val pb = ProgressBar(root.context, null, android.R.attr.progressBarStyleHorizontal).apply {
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
            text_color_res = R.color.mine_shaft
            textSize = 13F
        }

        val tvState = root.TextView {
            layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also { param ->
                param.bottomMargin = 8.dp
                param.gravity = gravity_bottom
                param.marginStart = 8.dp
            }
            drawable_padding = 6
            text = context.getString(R.string.playing)
            textSize = 10F
            text_color_res = R.color.mine_shaft
            visibility = gone
            drawable_start = R.drawable.ic_playing_progress
        }

        val tvDuration = root.TextView {
            layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also { param ->
                param.bottomMargin = 8.dp
                param.marginEnd = 8.dp
                param.gravity = gravity_bottom or gravity_right
            }
            text_color_res = R.color.mine_shaft
            textSize = 12F
        }

        val tvTry = root.TextView {
            layoutParams = FrameLayout.LayoutParams(26.dp, 16.dp).also { param ->
                param.gravity = gravity_top or gravity_right
                param.marginEnd= (-5).dp
                param.topMargin=(-5).dp
            }
            setBackgroundResource(R.drawable.bg_e60012_radius_5_5_0_5)
            text_color_res = R.color.mine_shaft
            gravity = gravity_center
            text = context.getString(R.string.try_play)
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
        val item = getItem(position) ?: return
        holder.currentData = item
        holder.tvTry.visibility = if (access||position!=0) gone else visible
        holder.tvState.visibility = if (playingIndex == position) View.VISIBLE else View.GONE
        holder.tvName.text = item.courseTitle
        holder.pb.progress = (item.coursePlayProgress * 1000).toInt()
        holder.pb.progressDrawable = if (playingIndex == position) {
            holder.pb.context.drawable(R.drawable.bg_pb_video_item_playing)
        } else {
            holder.pb.context.drawable(R.drawable.bg_pb_video_item_normal)
        }
        if (item.courseStatus == 1) {
            holder.tvDuration.text = DateUtils.formatElapsedTime(
                item.vodPlayInfo.duration.toLong()
            )
            holder.tvDuration.setTextColor(holder.tvDuration.context.color(R.color.mine_shaft))
            holder.tvName.setTextColor(holder.tvName.context.color(R.color.mine_shaft))
        } else {
            holder.tvDuration.text = holder.tvDuration.context.getString(R.string.to_be_updated)
            holder.tvDuration.setTextColor(holder.tvDuration.context.color(R.color.color909090))
            holder.tvName.setTextColor(holder.tvName.context.color(R.color.color909090))
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            when (payloads[0]) {
                REFRESH_SELECT -> {
                    holder.pb.progressDrawable = if (playingIndex == position) {
                        holder.pb.context.drawable(R.drawable.bg_pb_video_item_playing)
                    } else {
                        holder.pb.context.drawable(R.drawable.bg_pb_video_item_normal)
                    }
                    holder.tvState.visibility =
                        if (playingIndex == position) View.VISIBLE else View.GONE
                }
                REFRESH_PROGRESS -> {
                    holder.pb.progress =
                        (getItem(position).coursePlayProgress * 1000).toInt()
                }
                REFRESH_TRIAL -> {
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